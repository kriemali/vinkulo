/**
 * Utilidades para procesamiento de imágenes en el frontend
 */
const ImageUtils = {
    /**
     * Procesa un archivo de imagen, lo previsualiza y lo convierte a formato Base64
     * @param {File} file - El archivo de imagen seleccionado
     * @param {HTMLImageElement} previewElement - El elemento HTML donde se mostrará la vista previa
     * @param {HTMLInputElement} outputElement - El elemento input donde se guardará la cadena Base64
     * @param {Function} callback - Función opcional a ejecutar después de procesar la imagen
     */
    processImageFile: function(file, previewElement, outputElement, callback) {
        if (!file) {
            if (previewElement) {
                previewElement.style.display = 'none';
            }
            if (outputElement) {
                outputElement.value = '';
            }
            if (callback) {
                callback(null);
            }
            return;
        }

        // Crear vista previa si hay un elemento para mostrarla
        if (previewElement) {
            const imageURL = URL.createObjectURL(file);
            previewElement.src = imageURL;
            previewElement.style.display = 'block';
        }

        // Convertir imagen a Base64
        const reader = new FileReader();
        reader.onload = function(event) {
            // Obtenemos el resultado como ArrayBuffer
            const arrayBuffer = event.target.result;

            // Convertimos el ArrayBuffer a una string codificada en base64
            const base64String = btoa(
                new Uint8Array(arrayBuffer)
                    .reduce((data, byte) => data + String.fromCharCode(byte), '')
            );

            // Guardamos la string codificada en el campo de salida si existe
            if (outputElement) {
                outputElement.value = base64String;
            }

            // Ejecutamos el callback si existe
            if (callback) {
                callback(base64String);
            }
        };

        // Leemos el archivo como ArrayBuffer
        reader.readAsArrayBuffer(file);
    },

    /**
     * Configura un input de tipo file para procesar imágenes automáticamente
     * @param {string} fileInputId - ID del elemento input file
     * @param {string} previewElementId - ID del elemento de vista previa (opcional)
     * @param {string} outputElementId - ID del elemento donde guardar el Base64 (opcional)
     * @param {Function} callback - Función a ejecutar después de procesar (opcional)
     */
    setupImageUpload: function(fileInputId, previewElementId, outputElementId, callback) {
        const fileInput = document.getElementById(fileInputId);
        const previewElement = previewElementId ? document.getElementById(previewElementId) : null;
        const outputElement = outputElementId ? document.getElementById(outputElementId) : null;

        if (!fileInput) {
            console.error(`Elemento input con ID ${fileInputId} no encontrado`);
            return;
        }

        fileInput.addEventListener('change', function(e) {
            const file = e.target.files[0];
            ImageUtils.processImageFile(file, previewElement, outputElement, callback);
        });
    }
};