const { app, BrowserWindow } = require('electron')
const path = require('path')
const { startBackend, stopBackend } = require('./src/backendProcess')
const { startStaticServer, stopStaticServer } = require('./src/staticServer')

const BACKEND_PORT = 8080
const FRONTEND_PORT = 5173

function resolveBackendJarPath() {
  if (app.isPackaged) {
    return path.join(process.resourcesPath, 'backend', 'backend.jar')
  }
  return path.join(__dirname, '..', 'backend', 'target', 'backend-0.0.1-SNAPSHOT.jar')
}

function resolveBackendCwd() {
  if (app.isPackaged) {
    return path.join(process.resourcesPath, 'backend')
  }
  return path.join(__dirname, '..', 'backend')
}

function resolveFrontendDistPath() {
  if (app.isPackaged) {
    return path.join(process.resourcesPath, 'frontend', 'dist')
  }
  return path.join(__dirname, '..', 'frontend', 'dist')
}

let mainWindow = null

const JANELA_LARGURA = 400
const JANELA_ALTURA = 800
const JANELA_LARGURA_MINIMA = 380
const JANELA_ALTURA_MINIMA = 740

function createWindow() {
  mainWindow = new BrowserWindow({
    width: JANELA_LARGURA,
    height: JANELA_ALTURA,
    minWidth: JANELA_LARGURA_MINIMA,
    minHeight: JANELA_ALTURA_MINIMA,
    autoHideMenuBar: true,
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
    },
  })

  mainWindow.setAspectRatio(JANELA_LARGURA / JANELA_ALTURA)
  mainWindow.loadURL(`http://localhost:${FRONTEND_PORT}`)
}

app.whenReady().then(async () => {
  try {
    await startBackend({
      jarPath: resolveBackendJarPath(),
      cwd: resolveBackendCwd(),
      port: BACKEND_PORT,
    })
    await startStaticServer({
      rootDir: resolveFrontendDistPath(),
      port: FRONTEND_PORT,
    })
    createWindow()
  } catch (err) {
    console.error('Falha ao iniciar a Calculadora Desktop:', err)
    app.quit()
  }
})

app.on('window-all-closed', () => {
  stopBackend()
  stopStaticServer()
  app.quit()
})
