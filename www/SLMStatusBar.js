var exec = require('cordova/exec');

var SLMStatusBar = {

    /**
     * Establece el estilo del status bar.
     * @param {string} style - "default", "lightContent", "darkContent"
     */
    setStyle: function (style, success, error) {
        exec(success, error, 'SLMStatusBar', 'setStyle', [style || 'default']);
    },

    /**
     * Establece el color de fondo del status bar.
     * @param {string} color - Color hex "#RRGGBB"
     */
    setBackgroundColor: function (color, success, error) {
        exec(success, error, 'SLMStatusBar', 'setBackgroundColor', [color || '#000000']);
    },

    /**
     * Muestra el status bar.
     */
    show: function (success, error) {
        exec(success, error, 'SLMStatusBar', 'show', []);
    },

    /**
     * Oculta el status bar.
     */
    hide: function (success, error) {
        exec(success, error, 'SLMStatusBar', 'hide', []);
    },

    /**
     * Configura si el WebView se extiende debajo del status bar.
     * @param {boolean} overlay - true para overlay
     */
    setOverlaysWebView: function (overlay, success, error) {
        exec(success, error, 'SLMStatusBar', 'setOverlaysWebView', [overlay ? true : false]);
    },

    /**
     * Obtiene la altura del status bar en px.
     * Retorna: { height: number }
     */
    getHeight: function (success, error) {
        exec(success, error, 'SLMStatusBar', 'getHeight', []);
    }
};

module.exports = SLMStatusBar;
