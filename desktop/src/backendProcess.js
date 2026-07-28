const { spawn } = require('child_process')
const net = require('net')

let backendProcess = null

function waitForPort(port, host = '127.0.0.1', timeoutMs = 30000, intervalMs = 500) {
  const deadline = Date.now() + timeoutMs

  return new Promise((resolve, reject) => {
    function attempt() {
      const socket = net.connect(port, host)

      socket.once('connect', () => {
        socket.end()
        resolve()
      })

      socket.once('error', () => {
        socket.destroy()
        if (Date.now() > deadline) {
          reject(new Error(`Backend não respondeu na porta ${port} em ${timeoutMs}ms`))
        } else {
          setTimeout(attempt, intervalMs)
        }
      })
    }

    attempt()
  })
}

function startBackend({ jarPath, cwd, port }) {
  return new Promise((resolve, reject) => {
    backendProcess = spawn('java', ['-jar', jarPath], { cwd })

    backendProcess.stdout.on('data', (data) => process.stdout.write(`[backend] ${data}`))
    backendProcess.stderr.on('data', (data) => process.stderr.write(`[backend] ${data}`))
    backendProcess.on('error', reject)
    backendProcess.on('exit', (code) => {
      if (code !== null && code !== 0) {
        console.error(`Backend encerrou com código ${code}`)
      }
    })

    waitForPort(port).then(resolve).catch(reject)
  })
}

function stopBackend() {
  if (backendProcess) {
    backendProcess.kill()
    backendProcess = null
  }
}

module.exports = { startBackend, stopBackend }
