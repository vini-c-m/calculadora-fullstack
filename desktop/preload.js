const { contextBridge, ipcRenderer } = require('electron')

contextBridge.exposeInMainWorld('calculadoraDesktop', {
  setModo: (modo) => ipcRenderer.send('modo-calculadora:alterar', modo),
  minimizar: () => ipcRenderer.send('janela:minimizar'),
})
