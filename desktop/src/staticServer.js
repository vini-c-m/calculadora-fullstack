const http = require('http')
const fs = require('fs')
const path = require('path')

const MIME_TYPES = {
  '.html': 'text/html',
  '.js': 'text/javascript',
  '.css': 'text/css',
  '.json': 'application/json',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.ico': 'image/x-icon',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
}

let server = null

function startStaticServer({ rootDir, port }) {
  return new Promise((resolve, reject) => {
    server = http.createServer((req, res) => {
      const requestedPath = decodeURIComponent(req.url.split('?')[0])
      let filePath = path.join(rootDir, requestedPath)

      if (!filePath.startsWith(rootDir)) {
        res.writeHead(403)
        res.end('Forbidden')
        return
      }

      fs.stat(filePath, (err, stats) => {
        if (err || !stats.isFile()) {
          filePath = path.join(rootDir, 'index.html')
        }
        const ext = path.extname(filePath)
        res.writeHead(200, { 'Content-Type': MIME_TYPES[ext] || 'application/octet-stream' })
        fs.createReadStream(filePath).pipe(res)
      })
    })

    server.on('error', reject)
    server.listen(port, '127.0.0.1', () => resolve())
  })
}

function stopStaticServer() {
  if (server) {
    server.close()
    server = null
  }
}

module.exports = { startStaticServer, stopStaticServer }
