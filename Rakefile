require 'net/http'
require 'uri'
require 'fileutils'
require 'rbconfig'
require 'securerandom'

task default: %w[ci:deploy]

def load_env
  return {} unless File.file?('.env')

  File.readlines('.env').each_with_object({}) do |line, h|
    next if line.start_with?('#') || line.strip.empty?

    key, val = line.strip.split('=', 2)
    h[key] = val if key
  end
end

def which(cmd)
  exts = ENV['PATHEXT'] ? ENV['PATHEXT'].split(';') : ['']
  ENV['PATH'].split(File::PATH_SEPARATOR).each do |path|
    exts.each do |ext|
      exe = File.join(path, "#{cmd}#{ext}")
      return exe if File.executable?(exe) && !File.directory?(exe)
    end
  end
  nil
end

def container_cli
  return @container_cli if defined?(@container_cli) && @container_cli

  @container_cli =
    if which('docker') && system('docker info', out: File::NULL, err: File::NULL)
      'docker'
    elsif which('podman')
      'podman'
    end
  @container_cli
end

def compose_command
  cli = container_cli
  raise 'Neither Docker nor Podman is available/running' unless cli

  cli == 'docker' ? 'docker compose' : 'podman compose'
end

# Fills the machine-specific placeholders of a freshly copied .env: the absolute
# JENKINS_HOME path (identical on host and controller) and a random MobSF key.
def rewrite_env_placeholders
  return unless File.file?('.env')

  content = File.read('.env')
  home = File.expand_path('.ci/jenkins_home')
  windows_drive = RbConfig::CONFIG['host_os'] =~ /mswin|mingw/ && home =~ /\A[A-Za-z]:/
  # Podman runs in a WSL2 machine, which sees C:\ as /mnt/c.
  home = "/mnt/#{home[0].downcase}#{home[2..].tr('\\', '/')}" if windows_drive && container_cli == 'podman'
  content = content.gsub(/^JENKINS_HOME_PATH=.*$/, "JENKINS_HOME_PATH=#{home}")
  content = content.gsub(/^MOBSF_API_KEY=CHANGE_ME.*$/, "MOBSF_API_KEY=#{SecureRandom.hex(16)}")
  File.write('.env', content)
  puts "   .env generated (JENKINS_HOME_PATH=#{home})"
end

def gradle_prefix
  return '' if ENV['JAVA_HOME']

  if RbConfig::CONFIG['host_os'] =~ /darwin/
    as_jbr = '/Applications/Android Studio.app/Contents/jbr/Contents/Home'
    return "JAVA_HOME=\"#{as_jbr}\" " if File.directory?(as_jbr)
  end

  ''
end

# The gate is the exit code of koverVerify (80% bound declared in build.gradle.kts).
MIN_LINE_COVERAGE_PERCENT = 80
COVERAGE_GATE_TASK = 'koverVerify'

CI_VERIFY_TASKS = 'detekt ktlintCheck testDebugUnitTest verifyRoborazziDebug koverXmlReport koverHtmlReport koverLog'
CI_VERIFY_FLAGS = '--no-daemon'

def gradle(tasks_and_flags)
  cmd = "#{gradle_prefix}./gradlew #{tasks_and_flags}"
  puts "\n   $ #{cmd}"
  system(cmd)
end

def run_coverage_gate
  puts "\n Enforcing coverage gate: #{COVERAGE_GATE_TASK} " \
       "(#{MIN_LINE_COVERAGE_PERCENT}% line coverage, bound declared in build.gradle.kts)..."
  unless gradle("#{COVERAGE_GATE_TASK} #{CI_VERIFY_FLAGS}")
    puts "Coverage gate FAILED: `./gradlew #{COVERAGE_GATE_TASK}` exited non-zero."
    exit 1
  end
  puts 'Coverage gate passed.'
end

def kover_line_coverage(xml_path)
  return nil unless File.file?(xml_path)

  content = File.read(xml_path)
  tag = content.scan(/<counter\b[^>]*type="LINE"[^>]*>/).last
  return nil unless tag

  missed = tag[/missed="(\d+)"/, 1].to_i
  covered = tag[/covered="(\d+)"/, 1].to_i
  (covered + missed).zero? ? nil : [covered, missed]
rescue StandardError
  nil
end

def junit_passed_count(module_path)
  passed = 0
  ['testDebugUnitTest', 'testReleaseUnitTest'].each do |variant|
    dir = File.join(module_path, 'build', 'test-results', variant)
    next unless File.directory?(dir)

    Dir.glob(File.join(dir, '*.xml')).each do |xml_file|
      suite = File.read(xml_file)[/<testsuite\b[^>]*>/]
      next unless suite

      tests = suite[/tests="(\d+)"/, 1].to_i
      failures = suite[/failures="(\d+)"/, 1].to_i
      errors = suite[/errors="(\d+)"/, 1].to_i
      passed += (tests - failures - errors)
    rescue StandardError
      next
    end
  end
  passed
end

def print_coverage_report
  puts "\n --- Per-Module Verification Report (informational only) ---"
  printf " %-35s | %-12s | %-14s\n", 'Module', 'Tests Passed', 'Line Coverage'
  puts '-' * 70

  Dir.glob('**/build/reports/kover/report.xml').sort.each do |report_path|
    module_path = report_path.sub(%r{(^|/)build/reports/kover/report\.xml\z}, '')
    module_name = module_path.empty? ? 'root' : module_path

    covered, missed = kover_line_coverage(report_path)
    coverage_str = covered ? format('%.1f%%', covered * 100.0 / (covered + missed)) : 'n/a'

    printf " %-35s | %-12d | %-14s\n", module_name, junit_passed_count(module_path), coverage_str
  end

  puts '-' * 70
  puts " The table above is INFORMATIONAL. The enforced gate is `./gradlew #{COVERAGE_GATE_TASK}` " \
       "(#{MIN_LINE_COVERAGE_PERCENT}% line coverage, declared once in build.gradle.kts)."
end

def url_reachable?(url_string)
  uri = URI.parse(url_string)
  response = Net::HTTP.get_response(uri)
  %w[200 302].include?(response.code)
rescue StandardError
  false
end

namespace :ci do
  desc 'Deploy complete CI/CD environment (Jenkins + SonarQube + Registry)'
  task deploy: [:check_docker, :check_env_file, :start, :wait_for_services, 'dev:verify', :show_info]

  desc 'Undeploy CI/CD environment and clean volumes'
  task :undeploy do
    puts 'Undeploying CI/CD environment...'
    system("#{compose_command} down -v")
    puts 'Environment removed'
  end

  desc 'Start CI/CD containers'
  task start: [:check_docker, :check_deployment_file] do
    puts "Starting CI/CD environment with #{compose_command}..."
    system("#{compose_command} up -d --build --remove-orphans")
  end

  desc 'Stop CI/CD containers'
  task stop: [:check_docker] do
    puts 'Stopping containers...'
    system("#{compose_command} stop")
    system("#{compose_command} rm -f")
  end

  desc 'Restart CI/CD containers (without cleaning volumes)'
  task restart: [:stop, :start]

  desc 'Full recreate CI/CD environment (cleaning volumes)'
  task recreate: [:undeploy, :deploy]

  desc 'Show container status'
  task :status do
    puts 'Container Status:'
    system("#{compose_command} ps")
  end

  desc 'Show logs from all containers'
  task :logs do
    puts 'Showing logs (Ctrl+C to exit)...'
    exec "#{compose_command} logs -f --tail=100"
  end

  desc 'Clean container environment (images and volumes)'
  task :clean do
    puts 'Cleaning container environment...'
    system("#{container_cli} image prune -af")
    system("#{container_cli} volume prune -f")
    puts 'Cleanup complete'
  end

  desc 'Wait for all services to be healthy'
  task :wait_for_services do
    puts 'Waiting for all services to start...'

    env = load_env
    services = {
      'Jenkins' => "http://localhost:#{env['JENKINS_PORT'] || 8080}/login",
      'SonarQube' => "http://localhost:#{env['SONAR_PORT'] || 9000}",
      'Docker Registry' => "http://localhost:#{env['REGISTRY_PORT'] || 5000}/v2/",
      'QA Download Portal' => "http://localhost:#{env['APK_PORT'] || 8085}",
      'MobSF' => "http://localhost:#{env['MOBSF_PORT'] || 8000}/login/"
    }

    services.each do |name, url|
      puts "   Checking #{name}..."
      ready = false
      60.times do
        if url_reachable?(url)
          puts "   #{name} is ready!"
          ready = true
          break
        end
        sleep 5
        print '.'
      end
      raise "#{name} failed to start in time" unless ready
    end
  end

  desc 'Show access information'
  task :show_info do
    env = load_env
    puts "\n#{'=' * 50}"
    puts '  Simpsons Explorer CI/CD is ready!'
    puts '=' * 50
    puts "\n Jenkins: http://localhost:#{env['JENKINS_PORT'] || 8080} (user: #{env['JENKINS_ADMIN_USER'] || 'admin'}, password: see JENKINS_ADMIN_PASSWORD in .env)"
    puts " SonarQube: http://localhost:#{env['SONAR_PORT'] || 9000} (see scripts/sonar-bootstrap.sh)"
    puts " Docker Registry: http://localhost:#{env['REGISTRY_PORT'] || 5000}"
    puts " QA Download Portal: http://localhost:#{env['APK_PORT'] || 8085}"
    puts " MobSF: http://localhost:#{env['MOBSF_PORT'] || 8000} (REST API key in .env)"
    puts "\n Useful commands:"
    puts '   rake ci:logs      - View logs'
    puts '   rake ci:status    - Check status'
    puts ''
  end
end

namespace :config do
  desc 'Setup CI/CD and development environment'
  task :setup do
    puts 'CI/CD Environment Setup'
    puts '=' * 50

    if File.file?('.env')
      print ' .env file exists. Overwrite? (y/N): '
      exit unless STDIN.gets.chomp.downcase == 'y'
    end

    print "\nGitHub Username: "; username = STDIN.gets.chomp
    print 'GitHub Token: '; token = STDIN.gets.chomp
    print "Repo Owner (default: #{username}): "; owner = STDIN.gets.chomp
    owner = username if owner.empty?
    print 'Repo Name: '; repo_name = STDIN.gets.chomp
    print 'SonarQube Token (optional, for automation): '; sonar_token = STDIN.gets.chomp
    print 'Jenkins admin password (leave blank to keep the placeholder): '; jenkins_password = STDIN.gets.chomp

    if [username, token, owner, repo_name].any?(&:empty?)
      puts 'All fields required!'
      exit 1
    end

    puts "\nTesting GitHub connection..."
    uri = URI.parse("https://api.github.com/repos/#{owner}/#{repo_name}")
    http = Net::HTTP.new(uri.host, uri.port)
    http.use_ssl = true
    request = Net::HTTP::Get.new(uri.request_uri)
    request['Authorization'] = "token #{token}"
    response = http.request(request)

    if response.code == '200'
      puts 'GitHub connection successful!'
    else
      puts "Cannot access repository (Code: #{response.code}). Please check credentials."
      exit 1
    end

    File.write('.env', <<~ENV)
      GITHUB_USERNAME=#{username}
      GITHUB_TOKEN=#{token}
      GITHUB_REPO_OWNER=#{owner}
      GITHUB_REPO_NAME=#{repo_name}
      SONAR_TOKEN=#{sonar_token}
      JENKINS_PORT=8080
      JENKINS_ADMIN_USER=admin
      JENKINS_ADMIN_PASSWORD=#{jenkins_password.strip.empty? ? 'CHANGE_ME_local_admin_password' : jenkins_password.strip}
      SONAR_PORT=9000
      SONAR_DB_USER=sonar
      SONAR_DB_PASSWORD=CHANGE_ME_local_sonar_db_password
      SONAR_DB_NAME=sonar
      REGISTRY_PORT=5000
    ENV

    puts "\n.env file created!"
    puts 'Change JENKINS_ADMIN_PASSWORD and SONAR_DB_PASSWORD before any non-local deployment.'

    if File.file?('jenkins/casc.yaml')
      content = File.read('jenkins/casc.yaml')
      content.gsub!(/YOUR_USERNAME/, owner)
      content.gsub!(/YOUR_REPO_NAME/, repo_name)
      File.write('jenkins/casc.yaml', content)
      puts 'jenkins/casc.yaml updated!'
    end

    puts "\nSetup Complete! Run 'rake ci:deploy' to start."
  end
end

desc 'Setup development environment'
task setup: [:check_docker, :check_env_file, 'config:setup'] do
  puts "\nDevelopment environment ready!"
  puts 'Next step: rake ci:deploy'
end

desc 'Show help'
task :help do
  puts "\nSimpsons Explorer - Rake Tasks"
  puts '=' * 50
  puts 'rake dev:verify             - Same verification as CI (detekt, ktlint, screenshots, koverVerify gate)'
  puts 'rake dev:record_screenshots - Update Roborazzi reference images'
  puts 'rake dev:verify_screenshots - Verify images against reference'
  puts 'rake ci:deploy              - Setup CI/CD environment'
  puts 'rake ci:recreate            - Full wipe and redeploy CI/CD'
  puts 'rake ci:logs                - View environment logs'
  puts 'rake config:setup           - Configure environment (.env)'
  puts 'rake -T                     - Full task list'
end

task :check_docker do
  puts 'Checking container engine (Docker or Podman)...'
  raise 'Docker/Podman not found' unless which('docker') || which('podman')

  cli = container_cli
  raise 'Docker/Podman found but not running' unless cli

  puts "#{cli == 'docker' ? 'Docker' : 'Podman'} OK (compose: #{compose_command})"
end

task :check_env_file do
  if !File.file?('.env') && File.file?('.env.example')
    FileUtils.cp('.env.example', '.env')
    rewrite_env_placeholders
  end
end

task :check_deployment_file do
  raise 'docker-compose.yml missing' unless File.file?('docker-compose.yml')
end

namespace :dev do
  desc 'Verify all modules - identical Gradle invocation and coverage gate to CI'
  task :verify do
    puts "Full project verification (same Gradle invocation as the Jenkins 'Verify & Test' stage)..."

    unless gradle("#{CI_VERIFY_TASKS} #{CI_VERIFY_FLAGS}")
      puts 'Gradle verification failed (detekt / ktlint / screenshots / coverage reports)!'
      exit 1
    end

    run_coverage_gate
    print_coverage_report
    puts "\nVerification complete - same verdict as CI."
  end

  desc 'Run all tests, then the CI coverage gate (no static analysis)'
  task :test do
    unless gradle("testDebugUnitTest koverXmlReport koverHtmlReport koverLog #{CI_VERIFY_FLAGS}")
      puts 'Tests failed!'
      exit 1
    end

    run_coverage_gate
    print_coverage_report
  end

  desc 'Record Roborazzi Golden Images'
  task :record_screenshots do
    puts 'Recording reference images...'
    system("#{gradle_prefix}./gradlew recordRoborazziDebug --no-daemon")
  end

  desc 'Verify Roborazzi Screenshots'
  task :verify_screenshots do
    puts 'Verifying screenshots against the committed references...'
    system("#{gradle_prefix}./gradlew verifyRoborazziDebug --no-daemon")
  end

  desc 'Build the debug APK'
  task :assemble do
    system("#{gradle_prefix}./gradlew :app:assembleDebug --no-daemon") || (puts 'Build failed!' && exit(1))
    puts 'Debug APK built.'
  end
end
