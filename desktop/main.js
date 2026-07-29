const { app, BrowserWindow, ipcMain } = require('electron')
const path = require('path')
const { startBackend, stopBackend } = require('./src/backendProcess')
const { startStaticServer, stopStaticServer } = require('./src/staticServer')

const BACKEND_PORT = 8080
const FRONTEND_PORT = 5173

function resolveBackendJarPath() {
  if (app.isPackaged) {
    return path.join(process.resourcesPath, 'backend', 'backend.jar')
  }
  return path.join(__dirname, '..', 'backend', 'target', 'backend-1.0.0.jar')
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

// A janela é transparente (ver createWindow) para permitir cantos arredondados de verdade — o
// card visível é desenhado em CSS (Home.module.css .calculadora) com uma margem transparente ao
// redor onde a sombra (box-shadow) tem espaço para renderizar sem ser cortada pela borda da
// janela. MARGEM_SOMBRA precisa ser igual ao `margin` do .calculadora.
const MARGEM_SOMBRA = 24

// Tamanhos visíveis do card (o que o usuário percebe como "tamanho do app") — calibrados
// visualmente na Sprint 4. Não representam um contrato rígido.
const TAMANHOS_VISIVEIS = {
  BASICA: { largura: 340, altura: 560, larguraMinima: 320, alturaMinima: 520 },
  CIENTIFICA: { largura: 540, altura: 560, larguraMinima: 500, alturaMinima: 520 },
}

function comMargemDeSombra({ largura, altura, larguraMinima, alturaMinima }) {
  const folga = MARGEM_SOMBRA * 2
  return {
    largura: largura + folga,
    altura: altura + folga,
    larguraMinima: larguraMinima + folga,
    alturaMinima: alturaMinima + folga,
  }
}

// Dimensões reais da BrowserWindow (card visível + margem de sombra transparente).
const JANELAS = {
  BASICA: comMargemDeSombra(TAMANHOS_VISIVEIS.BASICA),
  CIENTIFICA: comMargemDeSombra(TAMANHOS_VISIVEIS.CIENTIFICA),
}

function createWindow() {
  const inicial = JANELAS.BASICA

  mainWindow = new BrowserWindow({
    width: inicial.largura,
    height: inicial.altura,
    minWidth: inicial.larguraMinima,
    minHeight: inicial.alturaMinima,
    frame: false,
    transparent: true,
    hasShadow: false,
    backgroundColor: '#00000000',
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      preload: path.join(__dirname, 'preload.js'),
    },
  })

  mainWindow.loadURL(`http://localhost:${FRONTEND_PORT}`)
}

// BrowserWindow.setSize aceita um terceiro parâmetro "animate", mas ele só tem efeito no macOS —
// no Windows (a plataforma alvo deste projeto) o redimensionamento seria instantâneo. Por isso a
// transição suave entre os modos é feita manualmente, interpolando os bounds da janela.
function animarRedimensionamento(win, larguraAlvo, alturaAlvo, duracaoMs = 200) {
  if (!win || win.isDestroyed()) return

  const bounds = win.getBounds()
  const larguraInicial = bounds.width
  const alturaInicial = bounds.height
  const deltaLargura = larguraAlvo - larguraInicial
  const deltaAltura = alturaAlvo - alturaInicial

  if (deltaLargura === 0 && deltaAltura === 0) return

  const passos = 12
  const intervaloMs = duracaoMs / passos
  let passoAtual = 0

  // Mesma curva do CSS (cubic-bezier(0.4, 0, 0.2, 1)) — devagar no início, rápido no meio, devagar
  // no fim — para a janela e o painel científico parecerem um único movimento coordenado.
  function easeInOutCubic(t) {
    return t < 0.5 ? 4 * t ** 3 : 1 - (-2 * t + 2) ** 3 / 2
  }

  const intervalo = setInterval(() => {
    if (win.isDestroyed()) {
      clearInterval(intervalo)
      return
    }

    passoAtual += 1
    const progresso = easeInOutCubic(passoAtual / passos)

    win.setBounds({
      x: bounds.x,
      y: bounds.y,
      width: Math.round(larguraInicial + deltaLargura * progresso),
      height: Math.round(alturaInicial + deltaAltura * progresso),
    })

    if (passoAtual >= passos) {
      clearInterval(intervalo)
      win.setBounds({ x: bounds.x, y: bounds.y, width: larguraAlvo, height: alturaAlvo })
    }
  }, intervaloMs)
}

function redimensionarParaModo(modo) {
  const config = JANELAS[modo]
  if (!config || !mainWindow || mainWindow.isDestroyed()) return

  // Ajusta o mínimo da janela para o modo alvo antes de animar — senão o Electron trava o
  // redimensionamento no mínimo antigo quando ele é maior que o tamanho de destino.
  mainWindow.setMinimumSize(config.larguraMinima, config.alturaMinima)
  animarRedimensionamento(mainWindow, config.largura, config.altura)
}

ipcMain.on('modo-calculadora:alterar', (_evento, modo) => redimensionarParaModo(modo))

ipcMain.on('janela:minimizar', () => {
  if (mainWindow && !mainWindow.isDestroyed()) mainWindow.minimize()
})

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
