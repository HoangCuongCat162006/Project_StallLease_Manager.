import { spawn } from 'node:child_process'
import { existsSync } from 'node:fs'
import { createInterface } from 'node:readline'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const rootDir = dirname(dirname(fileURLToPath(import.meta.url)))
const backendDir = join(rootDir, 'backend')
const frontendDir = join(rootDir, 'frontend')
const isWindows = process.platform === 'win32'

const args = process.argv.slice(2)
const getArg = (name, fallback) => {
  const index = args.indexOf(name)
  return index >= 0 ? args[index + 1] : fallback
}

const profile = getArg('--profile', 'demo')
const only = getArg('--only', 'all')
const children = []
let stopping = false

function ensurePath(path, label) {
  if (!existsSync(path)) {
    console.error(`${label} not found: ${path}`)
    process.exit(1)
  }
}

function runCommand(command, commandArgs, cwd) {
  if (!isWindows) {
    return spawn(command, commandArgs, { cwd, stdio: ['inherit', 'pipe', 'pipe'] })
  }

  return spawn('cmd.exe', ['/d', '/s', '/c', command, ...commandArgs], {
    cwd,
    stdio: ['inherit', 'pipe', 'pipe'],
  })
}

function pipeLines(child, name, stream) {
  const reader = createInterface({ input: stream })
  reader.on('line', (line) => {
    if (line.trim()) {
      console.log(`[${name}] ${line}`)
    }
  })
}

function startService(name, command, commandArgs, cwd) {
  const child = runCommand(command, commandArgs, cwd)
  children.push({ name, child })

  pipeLines(child, name, child.stdout)
  pipeLines(child, name, child.stderr)

  child.on('exit', (code) => {
    if (!stopping) {
      console.error(`[${name}] stopped with exit code ${code}`)
      stopAll()
      process.exit(code && code !== 0 ? code : 1)
    }
  })
}

function stopChild(child) {
  if (child.killed || child.exitCode !== null) {
    return
  }

  if (isWindows) {
    spawn('taskkill', ['/pid', String(child.pid), '/t', '/f'], { stdio: 'ignore' })
    return
  }

  child.kill('SIGTERM')
}

function stopAll() {
  stopping = true
  for (const { child } of children) {
    stopChild(child)
  }
}

process.on('SIGINT', () => {
  stopAll()
  process.exit(0)
})

process.on('SIGTERM', () => {
  stopAll()
  process.exit(0)
})

ensurePath(join(backendDir, isWindows ? 'mvnw.cmd' : 'mvnw'), 'Maven wrapper')
ensurePath(join(frontendDir, 'package.json'), 'Frontend package.json')

if (!['demo', 'mysql'].includes(profile)) {
  console.error('Profile must be demo or mysql.')
  process.exit(1)
}

if (!['all', 'backend', 'frontend'].includes(only)) {
  console.error('Only must be all, backend, or frontend.')
  process.exit(1)
}

if (only === 'all' || only === 'backend') {
  const backendArgs = ['spring-boot:run']
  if (profile === 'demo') {
    backendArgs.push('-Dspring-boot.run.profiles=demo')
  }

  startService('backend', isWindows ? 'mvnw.cmd' : './mvnw', backendArgs, backendDir)
}

if (only === 'all' || only === 'frontend') {
  startService('frontend', isWindows ? 'npm.cmd' : 'npm', ['run', 'dev', '--', '--strictPort'], frontendDir)
}

console.log('')
console.log('Full-stack dev is starting.')
console.log('Backend : http://localhost:8080')
console.log('Frontend: http://localhost:5173')
console.log('Stop both with the red Stop button or Ctrl+C.')
console.log('')
