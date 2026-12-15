const { app, BrowserWindow, dialog } = require('electron');
const { spawn } = require('child_process');
const path = require('path');
const fs = require('fs');

let backendProcess = null;
let mainWindow = null;

// 1. Arrancar el backend Spring Boot
function startBackend() {
    const isDev = !app.isPackaged;
    const jarPath = isDev
        ? path.join(__dirname, '..', 'target', 'tesoreria-0.0.1-SNAPSHOT.jar')
        : path.join(process.resourcesPath, 'backend', 'tesoreria.jar');

    const javaPath = isDev
        ? 'java' // En desarrollo usa el Java del sistema
        : path.join(process.resourcesPath, 'runtime', 'bin', 'java.exe');

    if (!fs.existsSync(jarPath)) {
        dialog.showErrorBox('Error', `No se encuentra el archivo: ${jarPath}`);
        app.quit();
        return;
    }

    backendProcess = spawn(javaPath, ['-jar', jarPath], {
        windowsHide: true, // Evita que se abra una ventana de consola
        stdio: 'ignore'
    });

    backendProcess.on('error', (err) => {
        dialog.showErrorBox('Error al iniciar el backend', err.message);
    });
}

// 2. Detener el backend al cerrar
function stopBackend() {
    if (backendProcess) {
        backendProcess.kill();
        backendProcess = null;
    }
}

// 3. Crear la ventana de la aplicación
function createWindow() {
    mainWindow = new BrowserWindow({
        width: 1280,
        height: 800,
        icon: path.join(__dirname, 'build', 'icon.ico'),
        webPreferences: {
            nodeIntegration: false,
            contextIsolation: true
        }
    });

    // Esperar unos segundos a que el backend esté listo
    setTimeout(() => {
        mainWindow.loadURL('https://localhost:8443');
    }, 5000);

    // Aceptar el certificado autofirmado para localhost
    mainWindow.webContents.on('certificate-error', (event, url, error, certificate, callback) => {
        if (url.startsWith('https://localhost:8443')) {
            event.preventDefault();
            callback(true);
        } else {
            callback(false);
        }
    });

    mainWindow.on('closed', () => {
        mainWindow = null;
        stopBackend();
    });
}

// 4. Ciclo de vida de la aplicación
app.whenReady().then(() => {
    startBackend();
    createWindow();

    app.on('activate', () => {
        if (BrowserWindow.getAllWindows().length === 0) createWindow();
    });
});

app.on('window-all-closed', () => {
    stopBackend();
    if (process.platform !== 'darwin') app.quit();
});

app.on('before-quit', () => {
    stopBackend();
});