package ireader.domain.js.loader

/**
 * Shared LNReader JS runtime polyfills & adapter code used by both Desktop (GraalVM)
 * and Android (J2V8) JS engines. Parsed once per runtime configuration and reused across plugins.
 *
 * NOTE: Regex literals are avoided in URL parsing helpers so GraalVM runtimes without TRegex
 * work identically to V8.
 */
internal object JSAdapterCode {

    val desktopCode: String by lazy {
        buildAdapterCode(includeLogBuffer = true, forceIntlPolyfill = true)
    }

    val androidCode: String by lazy {
        buildAdapterCode(includeLogBuffer = false, forceIntlPolyfill = false)
    }

    fun buildAdapterCode(
        includeLogBuffer: Boolean,
        forceIntlPolyfill: Boolean,
    ): String = buildString {
        append(if (includeLogBuffer) CONSOLE_WITH_BUFFER else CONSOLE_MINIMAL)
        if (forceIntlPolyfill) {
            append(FORCE_INTL_POLYFILL)
        }
        append(SHARED_CORE_ADAPTER)
    }

    private val CONSOLE_MINIMAL = """
        // Console polyfill
        (function() {
            var console = {};
            console.log = function() { globalThis.__consoleLog = Array.prototype.slice.call(arguments).join(' '); };
            console.error = function() { globalThis.__consoleError = Array.prototype.slice.call(arguments).join(' '); };
            console.warn = function() { };
            console.info = function() { };
            console.debug = function() { };
            globalThis.console = console;
        })();
    """.trimIndent() + "\n"

    private val CONSOLE_WITH_BUFFER = """
        // Console polyfill with log buffer
        (function() {
            globalThis.__consoleLogs = [];
            var console = {};
            console.log = function() { 
                var msg = '[JS] ' + Array.prototype.slice.call(arguments).join(' ');
                globalThis.__consoleLogs.push(msg);
                globalThis.__consoleLog = msg;
            };
            console.error = function() { 
                var msg = '[JS ERROR] ' + Array.prototype.slice.call(arguments).join(' ');
                globalThis.__consoleLogs.push(msg);
                globalThis.__consoleError = msg;
            };
            console.warn = function() {
                var msg = '[JS WARN] ' + Array.prototype.slice.call(arguments).join(' ');
                globalThis.__consoleLogs.push(msg);
            };
            console.info = function() {
                var msg = '[JS INFO] ' + Array.prototype.slice.call(arguments).join(' ');
                globalThis.__consoleLogs.push(msg);
            };
            console.debug = function() {
                var msg = '[JS DEBUG] ' + Array.prototype.slice.call(arguments).join(' ');
                globalThis.__consoleLogs.push(msg);
            };
            globalThis.console = console;
        })();


    """.trimIndent() + "\n"

    private val FORCE_INTL_POLYFILL = """
        // CRITICAL: Force-override Intl FIRST before any other code runs
        // This prevents ICU NoClassDefFoundError when dayjs or other libs use Intl
        (function() {
            var monthNames = ['January', 'February', 'March', 'April', 'May', 'June',
                              'July', 'August', 'September', 'October', 'November', 'December'];
            var monthNamesShort = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
                                   'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
            var dayNames = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
            var dayNamesShort = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
            
            function pad(n) { return n < 10 ? '0' + n : String(n); }
            
            // Force-override Intl completely to avoid ICU dependency
            // This MUST happen before any library (like dayjs) tries to use Intl
            var IntlPolyfill = {
                DateTimeFormat: function(locale, options) {
                    this.locale = locale || 'en';
                    this.options = options || {};
                },
                NumberFormat: function(locale, options) {
                    this.locale = locale || 'en';
                    this.options = options || {};
                },
                Collator: function(locale, options) {
                    this.locale = locale || 'en';
                    this.options = options || {};
                },
                PluralRules: function(locale, options) {
                    this.locale = locale || 'en';
                },
                RelativeTimeFormat: function(locale, options) {
                    this.locale = locale || 'en';
                    this.options = options || {};
                },
                ListFormat: function(locale, options) {
                    this.locale = locale || 'en';
                    this.options = options || {};
                },
                getCanonicalLocales: function(locales) {
                    if (!locales) return [];
                    if (typeof locales === 'string') return [locales];
                    return Array.prototype.slice.call(locales);
                }
            };
            
            IntlPolyfill.DateTimeFormat.prototype.format = function(date) {
                if (!(date instanceof Date)) date = new Date(date);
                if (isNaN(date.getTime())) return 'Invalid Date';
                var opts = this.options;
                if (opts.dateStyle === 'full') {
                    return dayNames[date.getDay()] + ', ' + monthNames[date.getMonth()] + ' ' + 
                           date.getDate() + ', ' + date.getFullYear();
                } else if (opts.dateStyle === 'long') {
                    return monthNames[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
                } else if (opts.dateStyle === 'medium') {
                    return monthNamesShort[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
                } else if (opts.dateStyle === 'short') {
                    return (date.getMonth() + 1) + '/' + date.getDate() + '/' + date.getFullYear();
                }
                return monthNames[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
            };
            IntlPolyfill.DateTimeFormat.prototype.formatToParts = function(date) {
                if (!(date instanceof Date)) date = new Date(date);
                return [
                    { type: 'month', value: monthNames[date.getMonth()] },
                    { type: 'literal', value: ' ' },
                    { type: 'day', value: String(date.getDate()) },
                    { type: 'literal', value: ', ' },
                    { type: 'year', value: String(date.getFullYear()) }
                ];
            };
            IntlPolyfill.DateTimeFormat.prototype.resolvedOptions = function() {
                return { locale: this.locale, calendar: 'gregory', numberingSystem: 'latn', timeZone: 'UTC' };
            };
            IntlPolyfill.DateTimeFormat.supportedLocalesOf = function() { return ['en']; };
            
            IntlPolyfill.NumberFormat.prototype.format = function(num) { return String(num); };
            IntlPolyfill.NumberFormat.prototype.formatToParts = function(num) {
                return [{ type: 'integer', value: String(Math.floor(num)) }];
            };
            IntlPolyfill.NumberFormat.prototype.resolvedOptions = function() {
                return { locale: this.locale, numberingSystem: 'latn' };
            };
            IntlPolyfill.NumberFormat.supportedLocalesOf = function() { return ['en']; };
            
            IntlPolyfill.Collator.prototype.compare = function(a, b) {
                return String(a).localeCompare(String(b));
            };
            IntlPolyfill.Collator.prototype.resolvedOptions = function() {
                return { locale: this.locale };
            };
            IntlPolyfill.Collator.supportedLocalesOf = function() { return ['en']; };
            
            IntlPolyfill.PluralRules.prototype.select = function(n) {
                return n === 1 ? 'one' : 'other';
            };
            IntlPolyfill.PluralRules.prototype.resolvedOptions = function() {
                return { locale: this.locale };
            };
            IntlPolyfill.PluralRules.supportedLocalesOf = function() { return ['en']; };
            
            IntlPolyfill.RelativeTimeFormat.prototype.format = function(value, unit) {
                var absVal = Math.abs(value);
                var suffix = value < 0 ? ' ago' : ' from now';
                return absVal + ' ' + unit + (absVal !== 1 ? 's' : '') + suffix;
            };
            IntlPolyfill.RelativeTimeFormat.prototype.resolvedOptions = function() {
                return { locale: this.locale };
            };
            IntlPolyfill.RelativeTimeFormat.supportedLocalesOf = function() { return ['en']; };
            
            IntlPolyfill.ListFormat.prototype.format = function(list) {
                return Array.prototype.slice.call(list).join(', ');
            };
            IntlPolyfill.ListFormat.prototype.resolvedOptions = function() {
                return { locale: this.locale };
            };
            IntlPolyfill.ListFormat.supportedLocalesOf = function() { return ['en']; };
            
            // FORCE override - don't check if exists, always replace
            globalThis.Intl = IntlPolyfill;
            
            // Override Date prototype methods to avoid ICU
            Date.prototype.toLocaleString = function(locale, options) {
                return monthNames[this.getMonth()] + ' ' + this.getDate() + ', ' + this.getFullYear() + 
                       ' ' + pad(this.getHours()) + ':' + pad(this.getMinutes()) + ':' + pad(this.getSeconds());
            };
            
            Date.prototype.toLocaleDateString = function(locale, options) {
                return monthNames[this.getMonth()] + ' ' + this.getDate() + ', ' + this.getFullYear();
            };
            
            Date.prototype.toLocaleTimeString = function(locale, options) {
                return pad(this.getHours()) + ':' + pad(this.getMinutes()) + ':' + pad(this.getSeconds());
            };
        })();


    """.trimIndent() + "\n"

    private val SHARED_CORE_ADAPTER = """
        // Helper function to check if URL is absolute (has protocol)
        function isAbsoluteUrl(url) {
            return url.indexOf('http://') === 0 || url.indexOf('https://') === 0;
        }
        
        // Helper function to parse URL without regex
        function parseUrl(fullUrl) {
            var result = { protocol: '', host: '', hostname: '', port: '', pathname: '/', search: '', hash: '' };
            var url = fullUrl;
            
            // Extract hash
            var hashIdx = url.indexOf('#');
            if (hashIdx !== -1) {
                result.hash = url.substring(hashIdx);
                url = url.substring(0, hashIdx);
            }
            
            // Extract search/query
            var queryIdx = url.indexOf('?');
            if (queryIdx !== -1) {
                result.search = url.substring(queryIdx);
                url = url.substring(0, queryIdx);
            }
            
            // Extract protocol
            var protoIdx = url.indexOf('://');
            if (protoIdx !== -1) {
                result.protocol = url.substring(0, protoIdx) + ':';
                url = url.substring(protoIdx + 3);
            }
            
            // Extract pathname
            var pathIdx = url.indexOf('/');
            if (pathIdx !== -1) {
                result.pathname = url.substring(pathIdx);
                url = url.substring(0, pathIdx);
            }
            
            // What remains is host (possibly with port)
            result.host = url;
            var portIdx = url.lastIndexOf(':');
            if (portIdx !== -1 && portIdx > url.lastIndexOf(']')) {
                result.hostname = url.substring(0, portIdx);
                result.port = url.substring(portIdx + 1);
            } else {
                result.hostname = url;
            }
            
            return result;
        }
        
        // Helper to get base URL (protocol + host)
        function getBaseUrl(url) {
            var protoIdx = url.indexOf('://');
            if (protoIdx === -1) return '';
            var rest = url.substring(protoIdx + 3);
            var pathIdx = rest.indexOf('/');
            if (pathIdx === -1) return url;
            return url.substring(0, protoIdx + 3 + pathIdx);
        }
        
        // Helper to get directory part of URL
        function getUrlDirectory(url) {
            var lastSlash = url.lastIndexOf('/');
            if (lastSlash === -1) return url;
            return url.substring(0, lastSlash + 1);
        }

        // URL polyfill
        if (typeof URL === 'undefined') {
            globalThis.URL = function(url, base) {
                if (url === null || url === undefined) throw new Error('Invalid URL');
                url = String(url);
                var fullUrl = url;
                if (base && !isAbsoluteUrl(url)) {
                    base = String(base);
                    if (url.indexOf('/') === 0) {
                        fullUrl = getBaseUrl(base) + url;
                    } else {
                        fullUrl = getUrlDirectory(base) + url;
                    }
                }
                if (!isAbsoluteUrl(fullUrl)) throw new Error('Invalid URL: ' + fullUrl);
                var parsed = parseUrl(fullUrl);
                this.protocol = parsed.protocol;
                this.host = parsed.host;
                this.hostname = parsed.hostname;
                this.port = parsed.port;
                this.pathname = parsed.pathname || '/';
                this.search = parsed.search;
                this.hash = parsed.hash;
                this.href = fullUrl;
                this.origin = this.protocol + '//' + this.host;
                this.toString = function() { return this.href; };
            };
        }

        if (typeof URLSearchParams === 'undefined') {
            globalThis.URLSearchParams = function(init) {
                this.params = {};
                if (init && typeof init === 'object') {
                    for (var key in init) {
                        if (Object.prototype.hasOwnProperty.call(init, key)) {
                            if (!this.params[key]) this.params[key] = [];
                            this.params[key].push(String(init[key]));
                        }
                    }
                } else if (typeof init === 'string') {
                    var query = init.indexOf('?') === 0 ? init.substring(1) : init;
                    if (query) {
                        var self = this;
                        query.split('&').forEach(function(pair) {
                            var parts = pair.split('=');
                            var key = decodeURIComponent(parts[0]);
                            var value = parts[1] ? decodeURIComponent(parts[1]) : '';
                            if (!self.params[key]) self.params[key] = [];
                            self.params[key].push(value);
                        });
                    }
                }
            };
            globalThis.URLSearchParams.prototype.append = function(key, value) {
                if (!this.params[key]) this.params[key] = [];
                this.params[key].push(String(value));
            };
            globalThis.URLSearchParams.prototype.set = function(key, value) {
                this.params[key] = [String(value)];
            };
            globalThis.URLSearchParams.prototype.get = function(key) {
                return this.params[key] ? this.params[key][0] : null;
            };
            globalThis.URLSearchParams.prototype.getAll = function(key) {
                return this.params[key] || [];
            };
            globalThis.URLSearchParams.prototype.has = function(key) {
                return key in this.params;
            };
            globalThis.URLSearchParams.prototype.delete = function(key) {
                delete this.params[key];
            };
            globalThis.URLSearchParams.prototype.keys = function() {
                return Object.keys(this.params);
            };
            globalThis.URLSearchParams.prototype.entries = function() {
                var result = [];
                for (var key in this.params) {
                    if (this.params.hasOwnProperty(key)) {
                        for (var i = 0; i < this.params[key].length; i++) {
                            result.push([key, this.params[key][i]]);
                        }
                    }
                }
                return result;
            };
            globalThis.URLSearchParams.prototype.forEach = function(callback) {
                for (var key in this.params) {
                    if (this.params.hasOwnProperty(key)) {
                        for (var i = 0; i < this.params[key].length; i++) {
                            callback(this.params[key][i], key, this);
                        }
                    }
                }
            };
            globalThis.URLSearchParams.prototype.toString = function() {
                var parts = [];
                for (var key in this.params) {
                    if (this.params.hasOwnProperty(key)) {
                        for (var i = 0; i < this.params[key].length; i++) {
                            parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(this.params[key][i]));
                        }
                    }
                }
                return parts.join('&');
            };
        }

        // Headers polyfill
        if (typeof Headers === 'undefined') {
            globalThis.Headers = function(init) {
                this.headers = {};
                if (init && typeof init === 'object') {
                    for (var key in init) {
                        if (init.hasOwnProperty(key)) {
                            this.headers[key.toLowerCase()] = String(init[key]);
                        }
                    }
                }
                this.get = function(name) { return this.headers[name.toLowerCase()] || null; };
                this.set = function(name, value) { this.headers[name.toLowerCase()] = String(value); };
            };
        }

        // FormData polyfill - needed for POST requests with form data
        if (typeof FormData === 'undefined') {
            globalThis.FormData = function() {
                this._data = {};
            };
            globalThis.FormData.prototype.append = function(key, value) {
                if (!this._data[key]) {
                    this._data[key] = [];
                }
                this._data[key].push(String(value));
            };
            globalThis.FormData.prototype.set = function(key, value) {
                this._data[key] = [String(value)];
            };
            globalThis.FormData.prototype.get = function(key) {
                return this._data[key] ? this._data[key][0] : null;
            };
            globalThis.FormData.prototype.getAll = function(key) {
                return this._data[key] || [];
            };
            globalThis.FormData.prototype.has = function(key) {
                return key in this._data;
            };
            globalThis.FormData.prototype.delete = function(key) {
                delete this._data[key];
            };
            globalThis.FormData.prototype.keys = function() {
                return Object.keys(this._data);
            };
            globalThis.FormData.prototype.entries = function() {
                var result = [];
                for (var key in this._data) {
                    if (this._data.hasOwnProperty(key)) {
                        for (var i = 0; i < this._data[key].length; i++) {
                            result.push([key, this._data[key][i]]);
                        }
                    }
                }
                return result;
            };
            globalThis.FormData.prototype.toString = function() {
                var parts = [];
                for (var key in this._data) {
                    if (this._data.hasOwnProperty(key)) {
                        for (var i = 0; i < this._data[key].length; i++) {
                            parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(this._data[key][i]));
                        }
                    }
                }
                return parts.join('&');
            };
        }

        // TextEncoder/TextDecoder polyfills
        if (typeof TextEncoder === 'undefined') {
            globalThis.TextEncoder = function() {
                this.encode = function(str) {
                    var utf8 = [];
                    for (var i = 0; i < str.length; i++) {
                        var c = str.charCodeAt(i);
                        if (c < 0x80) utf8.push(c);
                        else if (c < 0x800) utf8.push(0xc0 | (c >> 6), 0x80 | (c & 0x3f));
                        else utf8.push(0xe0 | (c >> 12), 0x80 | ((c >> 6) & 0x3f), 0x80 | (c & 0x3f));
                    }
                    return new Uint8Array(utf8);
                };
            };
        }

        if (typeof TextDecoder === 'undefined') {
            globalThis.TextDecoder = function() {
                this.decode = function(bytes) {
                    var str = '';
                    for (var i = 0; i < bytes.length; i++) {
                        str += String.fromCharCode(bytes[i]);
                    }
                    return str;
                };
            };
        }

        // setTimeout/setInterval stubs
        globalThis.setTimeout = function(callback, delay) { callback(); return 0; };
        globalThis.setInterval = function(callback, delay) { return 0; };
        globalThis.clearTimeout = function(id) { };
        globalThis.clearInterval = function(id) { };

        // Intl polyfill - provides basic date/number formatting without ICU
        // This is needed because GraalVM JS may not have ICU support
        if (typeof Intl === 'undefined' || typeof Intl.DateTimeFormat === 'undefined') {
            globalThis.Intl = globalThis.Intl || {};
            
            // Month names for formatting
            var monthNames = ['January', 'February', 'March', 'April', 'May', 'June',
                              'July', 'August', 'September', 'October', 'November', 'December'];
            var monthNamesShort = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
                                   'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
            var dayNames = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
            var dayNamesShort = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
            
            globalThis.Intl.DateTimeFormat = function(locale, options) {
                this.locale = locale || 'en';
                this.options = options || {};
            };
            
            globalThis.Intl.DateTimeFormat.prototype.format = function(date) {
                if (!(date instanceof Date)) {
                    date = new Date(date);
                }
                if (isNaN(date.getTime())) {
                    return 'Invalid Date';
                }
                
                var opts = this.options;
                var parts = [];
                
                // Handle dateStyle shortcuts
                if (opts.dateStyle === 'full') {
                    return dayNames[date.getDay()] + ', ' + monthNames[date.getMonth()] + ' ' + 
                           date.getDate() + ', ' + date.getFullYear();
                } else if (opts.dateStyle === 'long') {
                    return monthNames[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
                } else if (opts.dateStyle === 'medium') {
                    return monthNamesShort[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
                } else if (opts.dateStyle === 'short') {
                    return (date.getMonth() + 1) + '/' + date.getDate() + '/' + date.getFullYear();
                }
                
                // Handle individual options
                if (opts.weekday === 'long') parts.push(dayNames[date.getDay()]);
                else if (opts.weekday === 'short') parts.push(dayNamesShort[date.getDay()]);
                
                if (opts.month === 'long') parts.push(monthNames[date.getMonth()]);
                else if (opts.month === 'short') parts.push(monthNamesShort[date.getMonth()]);
                else if (opts.month === 'numeric') parts.push(String(date.getMonth() + 1));
                else if (opts.month === '2-digit') parts.push(String(date.getMonth() + 1).padStart(2, '0'));
                
                if (opts.day === 'numeric') parts.push(String(date.getDate()));
                else if (opts.day === '2-digit') parts.push(String(date.getDate()).padStart(2, '0'));
                
                if (opts.year === 'numeric') parts.push(String(date.getFullYear()));
                else if (opts.year === '2-digit') parts.push(String(date.getFullYear()).slice(-2));
                
                if (parts.length === 0) {
                    // Default format: Month Day, Year
                    return monthNames[date.getMonth()] + ' ' + date.getDate() + ', ' + date.getFullYear();
                }
                
                return parts.join(' ');
            };
            
            globalThis.Intl.DateTimeFormat.prototype.resolvedOptions = function() {
                return {
                    locale: this.locale,
                    calendar: 'gregory',
                    numberingSystem: 'latn',
                    timeZone: 'UTC'
                };
            };
            
            // NumberFormat polyfill
            globalThis.Intl.NumberFormat = function(locale, options) {
                this.locale = locale || 'en';
                this.options = options || {};
            };
            
            globalThis.Intl.NumberFormat.prototype.format = function(num) {
                return String(num);
            };
        }

        // atob/btoa polyfills for base64 encoding/decoding
        if (typeof atob === 'undefined') {
            globalThis.atob = function(str) {
                var chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=';
                var output = '';
                str = String(str).replace(/=+$/, '');
                for (var bc = 0, bs, buffer, idx = 0; buffer = str.charAt(idx++);
                    ~buffer && (bs = bc % 4 ? bs * 64 + buffer : buffer, bc++ % 4) ? output += String.fromCharCode(255 & bs >> (-2 * bc & 6)) : 0) {
                    buffer = chars.indexOf(buffer);
                }
                return output;
            };
        }
        
        if (typeof btoa === 'undefined') {
            globalThis.btoa = function(str) {
                var chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=';
                var output = '';
                for (var block, charCode, idx = 0, map = chars;
                    str.charAt(idx | 0) || (map = '=', idx % 1);
                    output += map.charAt(63 & block >> 8 - idx % 1 * 8)) {
                    charCode = str.charCodeAt(idx += 3/4);
                    block = block << 8 | charCode;
                }
                return output;
            };
        }

        // Object.assign polyfill
        if (typeof Object.assign !== 'function') {
            Object.assign = function(target) {
                if (target == null) throw new TypeError('Cannot convert undefined or null to object');
                var to = Object(target);
                for (var i = 1; i < arguments.length; i++) {
                    var source = arguments[i];
                    if (source != null) {
                        for (var key in source) {
                            if (Object.prototype.hasOwnProperty.call(source, key)) {
                                to[key] = source[key];
                            }
                        }
                    }
                }
                return to;
            };
        }

        // Array.from polyfill
        if (!Array.from) {
            Array.from = function(arrayLike, mapFn, thisArg) {
                var arr = [];
                var len = arrayLike.length;
                for (var i = 0; i < len; i++) {
                    arr.push(mapFn ? mapFn.call(thisArg, arrayLike[i], i) : arrayLike[i]);
                }
                return arr;
            };
        }

        // Array.prototype.find polyfill
        if (!Array.prototype.find) {
            Array.prototype.find = function(predicate, thisArg) {
                for (var i = 0; i < this.length; i++) {
                    if (predicate.call(thisArg, this[i], i, this)) return this[i];
                }
                return undefined;
            };
        }

        // Array.prototype.findIndex polyfill
        if (!Array.prototype.findIndex) {
            Array.prototype.findIndex = function(predicate, thisArg) {
                for (var i = 0; i < this.length; i++) {
                    if (predicate.call(thisArg, this[i], i, this)) return i;
                }
                return -1;
            };
        }

        // Array.prototype.includes polyfill
        if (!Array.prototype.includes) {
            Array.prototype.includes = function(searchElement, fromIndex) {
                var start = fromIndex || 0;
                for (var i = start; i < this.length; i++) {
                    if (this[i] === searchElement) return true;
                }
                return false;
            };
        }

        // Array.prototype.flat polyfill
        if (!Array.prototype.flat) {
            Array.prototype.flat = function(depth) {
                depth = depth === undefined ? 1 : Math.floor(depth);
                if (depth < 1) return Array.prototype.slice.call(this);
                return (function flatten(arr, d) {
                    var result = [];
                    for (var i = 0; i < arr.length; i++) {
                        if (Array.isArray(arr[i]) && d > 0) {
                            result = result.concat(flatten(arr[i], d - 1));
                        } else {
                            result.push(arr[i]);
                        }
                    }
                    return result;
                })(this, depth);
            };
        }

        // Array.prototype.flatMap polyfill
        if (!Array.prototype.flatMap) {
            Array.prototype.flatMap = function(callback, thisArg) {
                return this.map(callback, thisArg).flat(1);
            };
        }

        // String.prototype.includes polyfill
        if (!String.prototype.includes) {
            String.prototype.includes = function(search, start) {
                return this.indexOf(search, start) !== -1;
            };
        }

        // String.prototype.startsWith polyfill
        if (!String.prototype.startsWith) {
            String.prototype.startsWith = function(search, pos) {
                pos = pos || 0;
                return this.substr(pos, search.length) === search;
            };
        }

        // String.prototype.endsWith polyfill
        if (!String.prototype.endsWith) {
            String.prototype.endsWith = function(search, length) {
                if (length === undefined || length > this.length) length = this.length;
                return this.substring(length - search.length, length) === search;
            };
        }

        // String.prototype.padStart polyfill
        if (!String.prototype.padStart) {
            String.prototype.padStart = function(targetLength, padString) {
                targetLength = targetLength >> 0;
                padString = String(padString || ' ');
                if (this.length >= targetLength) return String(this);
                targetLength = targetLength - this.length;
                if (targetLength > padString.length) {
                    padString += padString.repeat(targetLength / padString.length);
                }
                return padString.slice(0, targetLength) + String(this);
            };
        }

        // String.prototype.padEnd polyfill
        if (!String.prototype.padEnd) {
            String.prototype.padEnd = function(targetLength, padString) {
                targetLength = targetLength >> 0;
                padString = String(padString || ' ');
                if (this.length >= targetLength) return String(this);
                targetLength = targetLength - this.length;
                if (targetLength > padString.length) {
                    padString += padString.repeat(targetLength / padString.length);
                }
                return String(this) + padString.slice(0, targetLength);
            };
        }

        // String.prototype.repeat polyfill
        if (!String.prototype.repeat) {
            String.prototype.repeat = function(count) {
                if (count < 0) throw new RangeError('repeat count must be non-negative');
                if (count === Infinity) throw new RangeError('repeat count must be less than infinity');
                count = Math.floor(count);
                if (this.length === 0 || count === 0) return '';
                var result = '';
                for (var i = 0; i < count; i++) result += this;
                return result;
            };
        }

        // String.prototype.trim polyfill
        if (!String.prototype.trim) {
            String.prototype.trim = function() {
                return this.replace(/^[\s\uFEFF\xA0]+|[\s\uFEFF\xA0]+$/g, '');
            };
        }

        // String.prototype.trimStart polyfill
        if (!String.prototype.trimStart) {
            String.prototype.trimStart = function() {
                return this.replace(/^[\s\uFEFF\xA0]+/, '');
            };
        }

        // String.prototype.trimEnd polyfill
        if (!String.prototype.trimEnd) {
            String.prototype.trimEnd = function() {
                return this.replace(/[\s\uFEFF\xA0]+$/, '');
            };
        }

        // Object.entries polyfill
        if (!Object.entries) {
            Object.entries = function(obj) {
                var result = [];
                for (var key in obj) {
                    if (Object.prototype.hasOwnProperty.call(obj, key)) {
                        result.push([key, obj[key]]);
                    }
                }
                return result;
            };
        }

        // Object.values polyfill
        if (!Object.values) {
            Object.values = function(obj) {
                var result = [];
                for (var key in obj) {
                    if (Object.prototype.hasOwnProperty.call(obj, key)) {
                        result.push(obj[key]);
                    }
                }
                return result;
            };
        }

        // Object.keys polyfill
        if (!Object.keys) {
            Object.keys = function(obj) {
                var result = [];
                for (var key in obj) {
                    if (Object.prototype.hasOwnProperty.call(obj, key)) {
                        result.push(key);
                    }
                }
                return result;
            };
        }

        // Object.fromEntries polyfill
        if (!Object.fromEntries) {
            Object.fromEntries = function(entries) {
                var obj = {};
                for (var i = 0; i < entries.length; i++) {
                    obj[entries[i][0]] = entries[i][1];
                }
                return obj;
            };
        }

        // Number.isNaN polyfill
        if (!Number.isNaN) {
            Number.isNaN = function(value) {
                return typeof value === 'number' && value !== value;
            };
        }

        // Number.isFinite polyfill
        if (!Number.isFinite) {
            Number.isFinite = function(value) {
                return typeof value === 'number' && isFinite(value);
            };
        }

        // Number.isInteger polyfill
        if (!Number.isInteger) {
            Number.isInteger = function(value) {
                return typeof value === 'number' && isFinite(value) && Math.floor(value) === value;
            };
        }

        // Wrapper function for plugins
        function wrapPlugin(plugin) {
            var wrapper = {};
            
            // Cache for parseNovel results to avoid duplicate network requests
            // Key: URL path, Value: { promise: Promise<novelData>, timestamp: Date.now() }
            var parseNovelCache = {};
            var CACHE_TTL = 60000; // Cache for 60 seconds
            
            // Helper to get cached parseNovel result or fetch new one
            function getCachedParseNovel(pathUrl) {
                var cached = parseNovelCache[pathUrl];
                var now = Date.now();
                
                // Return cached promise if still valid
                if (cached && (now - cached.timestamp) < CACHE_TTL) {
                    return cached.promise;
                }
                
                // Fetch new data and cache the in-flight Promise immediately so concurrent callers share it
                var p = Promise.resolve().then(function() {
                    return plugin.parseNovel(pathUrl);
                });
                parseNovelCache[pathUrl] = { promise: p, timestamp: now };
                return p;
            }
            
            // Helper to extract path from URL
            function extractPathUrl(url) {
                var pathUrl = url;
                if (plugin.site && url.indexOf(plugin.site) === 0) {
                    pathUrl = url.substring(plugin.site.length);
                } else if (url.indexOf('http://') === 0 || url.indexOf('https://') === 0) {
                    try {
                        var urlObj = new URL(url);
                        pathUrl = urlObj.pathname + urlObj.search + urlObj.hash;
                    } catch(e) {}
                }
                // Normalize path depending on plugin.site trailing slash
                // If site ends with '/', path must NOT start with '/' (prevents double slash // 404s)
                // If site does not end with '/', path MUST start with '/'
                if (plugin.site && plugin.site.endsWith('/')) {
                    pathUrl = pathUrl.replace(/^\/+/, '');
                } else if (pathUrl.indexOf('/') !== 0) {
                    pathUrl = '/' + pathUrl;
                }
                return pathUrl;
            }
            
            // Helper to resolve relative URLs to absolute using plugin.site
            function resolveUrl(url, baseUrl) {
                if (!url) return "";
                // Already absolute URL
                if (url.indexOf('http://') === 0 || url.indexOf('https://') === 0) {
                    return url;
                }
                // Data URL or blob URL - return as is
                if (url.indexOf('data:') === 0 || url.indexOf('blob:') === 0) {
                    return url;
                }
                // Relative URL - prepend base URL
                if (baseUrl) {
                    var base = baseUrl.replace(/\/+$/, ''); // Remove trailing slashes
                    if (url.indexOf('/') === 0) {
                        return base + url;
                    } else {
                        return base + '/' + url;
                    }
                }
                return url;
            }
            
            wrapper.getId = function() { return plugin.id || "unknown"; };
            wrapper.getName = function() { return plugin.name || "Unknown Plugin"; };
            wrapper.getSite = function() { return plugin.site || ""; };
            wrapper.getVersion = function() { return plugin.version || "1.0.0"; };
            wrapper.getLang = function() { return plugin.lang || "en"; };
            wrapper.getIcon = function() { return plugin.icon || ""; };

            wrapper.searchNovels = function(query, page) {
                console.log('[LNReader Wrapper] searchNovels called with query:', query, 'page:', page);
                console.log('[LNReader Wrapper] plugin.searchNovels exists:', typeof plugin.searchNovels === 'function');
                
                if (typeof plugin.searchNovels === 'function') {
                    return Promise.resolve(plugin.searchNovels(query, page)).then(function(results) {
                        console.log('[LNReader Wrapper] searchNovels returned:', results ? (Array.isArray(results) ? results.length + ' items' : typeof results) : 'null/undefined');
                        if (!Array.isArray(results)) return [];
                        return results.map(function(r) {
                            var novelUrl = r.url || r.path || "";
                            var novelCover = resolveUrl(r.cover || r.image || "", plugin.site);
                            return { name: r.name || r.title || "", url: novelUrl, cover: novelCover };
                        });
                    }).catch(function(err) {
                        console.log('[LNReader Wrapper] searchNovels ERROR:', err.message || String(err));
                        return [];
                    });
                }
                console.log('[LNReader Wrapper] No searchNovels method found');
                return Promise.resolve([]);
            };

            wrapper.popularNovels = function(page) {
                console.log('[LNReader Wrapper] ========== POPULAR NOVELS START ==========');
                console.log('[LNReader Wrapper] popularNovels called with page:', page);
                console.log('[LNReader Wrapper] plugin.popularNovels exists:', typeof plugin.popularNovels === 'function');
                console.log('[LNReader Wrapper] plugin.popularNovels.length (arg count):', typeof plugin.popularNovels === 'function' ? plugin.popularNovels.length : 'N/A');
                
                if (typeof plugin.popularNovels === 'function') {
                    var result;
                    var options = { showLatestNovels: false, filters: plugin.filters };
                    if (plugin.popularNovels.length <= 1) {
                        console.log('[LNReader Wrapper] Calling popularNovels with 1 arg (page only)');
                        result = plugin.popularNovels(page);
                    } else {
                        // Pass showLatestNovels: false to get Popular sorting.
                        // Pass plugin.filters (filter definitions with default values) to support
                        // plugins that require filters (like LightNovelPub).
                        // For plugins like NovelFire that check showLatestNovels first, this still works
                        // because the default filter values produce the same Popular sorting.
                        console.log('[LNReader Wrapper] Calling popularNovels with 2 args');
                        console.log('[LNReader Wrapper] options.showLatestNovels:', options.showLatestNovels);
                        console.log('[LNReader Wrapper] options.filters exists:', !!options.filters);
                        if (options.filters && options.filters.sort) {
                            console.log('[LNReader Wrapper] options.filters.sort.value:', options.filters.sort.value);
                        }
                        result = plugin.popularNovels(page, options);
                    }
                    return Promise.resolve(result).then(function(results) {
                        console.log('[LNReader Wrapper] popularNovels returned:', results ? (Array.isArray(results) ? results.length + ' items' : typeof results) : 'null/undefined');
                        if (results && results.length > 0) {
                            console.log('[LNReader Wrapper] POPULAR First 3 novels:', results.slice(0, 3).map(function(r) { return r.name || r.title; }).join(', '));
                        }
                        console.log('[LNReader Wrapper] ========== POPULAR NOVELS END ==========');
                        if (!Array.isArray(results)) return [];
                        return results.map(function(r) {
                            var novelUrl = r.url || r.path || "";
                            var novelCover = resolveUrl(r.cover || r.image || "", plugin.site);
                            return { name: r.name || r.title || "", url: novelUrl, cover: novelCover };
                        });
                    }).catch(function(err) {
                        console.log('[LNReader Wrapper] popularNovels ERROR:', err.message || String(err));
                        console.log('[LNReader Wrapper] ========== POPULAR NOVELS END (ERROR) ==========');
                        return [];
                    });
                }
                console.log('[LNReader Wrapper] No popularNovels method found');
                console.log('[LNReader Wrapper] ========== POPULAR NOVELS END ==========');
                return Promise.resolve([]);
            };

            wrapper.latestNovels = function(page) {
                console.log('[LNReader Wrapper] ========== LATEST NOVELS START ==========');
                console.log('[LNReader Wrapper] latestNovels called with page:', page);
                console.log('[LNReader Wrapper] plugin.latestNovels exists:', typeof plugin.latestNovels === 'function');
                console.log('[LNReader Wrapper] plugin.popularNovels exists:', typeof plugin.popularNovels === 'function');
                console.log('[LNReader Wrapper] plugin.popularNovels.length (arg count):', typeof plugin.popularNovels === 'function' ? plugin.popularNovels.length : 'N/A');
                
                if (typeof plugin.latestNovels === 'function') {
                    console.log('[LNReader Wrapper] Using native latestNovels method');
                    var result;
                    if (plugin.latestNovels.length <= 1) {
                        result = plugin.latestNovels(page);
                    } else {
                        // Pass showLatestNovels: true to get Latest sorting.
                        // Pass plugin.filters to support plugins that require filters.
                        // The showLatestNovels: true flag takes precedence in plugins like NovelFire.
                        result = plugin.latestNovels(page, { showLatestNovels: true, filters: plugin.filters });
                    }
                    return Promise.resolve(result).then(function(results) {
                        console.log('[LNReader Wrapper] latestNovels returned', results ? results.length : 0, 'items');
                        if (results && results.length > 0) {
                            console.log('[LNReader Wrapper] LATEST First 3 novels:', results.slice(0, 3).map(function(r) { return r.name || r.title; }).join(', '));
                        }
                        console.log('[LNReader Wrapper] ========== LATEST NOVELS END ==========');
                        if (!Array.isArray(results)) return [];
                        return results.map(function(r) {
                            var novelUrl = r.url || r.path || "";
                            var novelCover = resolveUrl(r.cover || r.image || "", plugin.site);
                            return { name: r.name || r.title || "", url: novelUrl, cover: novelCover };
                        });
                    });
                }
                // Fallback: Call popularNovels with showLatestNovels: true
                // This is the standard LNReader pattern - most plugins only have popularNovels
                // with a showLatestNovels option to switch between Latest and Popular.
                console.log('[LNReader Wrapper] FALLBACK: No native latestNovels, calling popularNovels with showLatestNovels: true');
                if (typeof plugin.popularNovels === 'function') {
                    var options = { showLatestNovels: true, filters: plugin.filters };
                    console.log('[LNReader Wrapper] options.showLatestNovels:', options.showLatestNovels);
                    console.log('[LNReader Wrapper] options.filters exists:', !!options.filters);
                    if (options.filters && options.filters.sort) {
                        console.log('[LNReader Wrapper] options.filters.sort.value:', options.filters.sort.value);
                    }
                    var result = plugin.popularNovels(page, options);
                    return Promise.resolve(result).then(function(results) {
                        console.log('[LNReader Wrapper] popularNovels (as latest) returned', results ? results.length : 0, 'items');
                        if (results && results.length > 0) {
                            console.log('[LNReader Wrapper] LATEST (via popularNovels) First 3 novels:', results.slice(0, 3).map(function(r) { return r.name || r.title; }).join(', '));
                        }
                        console.log('[LNReader Wrapper] ========== LATEST NOVELS END ==========');
                        if (!Array.isArray(results)) return [];
                        return results.map(function(r) {
                            var novelUrl = r.url || r.path || "";
                            var novelCover = resolveUrl(r.cover || r.image || "", plugin.site);
                            return { name: r.name || r.title || "", url: novelUrl, cover: novelCover };
                        });
                    });
                }
                console.log('[LNReader Wrapper] No popularNovels method found, returning empty');
                console.log('[LNReader Wrapper] ========== LATEST NOVELS END ==========');
                return Promise.resolve([]);
            };

            wrapper.getNovelDetails = function(url) {
                if (typeof plugin.parseNovel === 'function') {
                    var pathUrl = extractPathUrl(url);
                    return getCachedParseNovel(pathUrl).then(function(d) {
                        // Only report totalPages > 1 if source actually has parsePage function
                        var hasPagination = typeof plugin.parsePage === 'function' && d.totalPages > 1;
                        return {
                            name: d.name || d.title || "",
                            url: d.url || d.path || url,
                            cover: resolveUrl(d.cover || d.image || "", plugin.site),
                            author: d.author || null,
                            description: d.description || d.summary || null,
                            genres: Array.isArray(d.genres) ? d.genres : [],
                            status: d.status || null,
                            totalChapterPages: hasPagination ? d.totalPages : 1
                        };
                    });
                }
                return Promise.resolve({ name: "", url: url, cover: "", author: null, description: null, genres: [], status: null, totalChapterPages: 1 });
            };

            wrapper.getChapters = function(url) {
                if (typeof plugin.parseNovel === 'function') {
                    var pathUrl = extractPathUrl(url);
                    return getCachedParseNovel(pathUrl).then(function(novel) {
                        // If novel has chapters directly, return them (non-paginated source)
                        if (novel && Array.isArray(novel.chapters) && novel.chapters.length > 0) {
                            return novel.chapters.map(function(c) {
                                var chapterUrl = c.url || c.path || "";
                                return { name: c.name || c.title || "", url: chapterUrl, releaseTime: c.releaseTime || c.date || null };
                            });
                        }
                        
                        // If source has parsePage and totalPages > 1, load first page only
                        if (typeof plugin.parsePage === 'function' && novel && novel.totalPages > 1) {
                            return Promise.resolve(plugin.parsePage(pathUrl, "1")).then(function(pageResult) {
                                if (pageResult && Array.isArray(pageResult.chapters)) {
                                    return pageResult.chapters.map(function(c) {
                                        var chapterUrl = c.url || c.path || "";
                                        return { name: c.name || c.title || "", url: chapterUrl, releaseTime: c.releaseTime || c.date || null };
                                    });
                                }
                                return [];
                            });
                        }
                        
                        return [];
                    });
                }
                return Promise.resolve([]);
            };
            
            wrapper.getChaptersPage = function(url, page) {
                if (typeof plugin.parseNovel === 'function') {
                    var pathUrl = extractPathUrl(url);
                    return getCachedParseNovel(pathUrl).then(function(novel) {
                        // Check if source actually supports pagination (has parsePage AND totalPages > 1)
                        var hasPagination = typeof plugin.parsePage === 'function' && novel && novel.totalPages > 1;
                        
                        // If no pagination support, return all chapters from parseNovel as single page
                        if (!hasPagination) {
                            if (novel && Array.isArray(novel.chapters) && novel.chapters.length > 0) {
                                var chapters = novel.chapters.map(function(c) {
                                    var chapterUrl = c.url || c.path || "";
                                    return { name: c.name || c.title || "", url: chapterUrl, releaseTime: c.releaseTime || c.date || null };
                                });
                                return { chapters: chapters, totalPages: 1, currentPage: 1 };
                            }
                            return { chapters: [], totalPages: 1, currentPage: 1 };
                        }
                        
                        // Source supports pagination - use parsePage with page as String
                        var totalPages = novel.totalPages;
                        return Promise.resolve(plugin.parsePage(pathUrl, String(page))).then(function(pageResult) {
                            var chapters = [];
                            if (pageResult && Array.isArray(pageResult.chapters)) {
                                chapters = pageResult.chapters.map(function(c) {
                                    var chapterUrl = c.url || c.path || "";
                                    return { 
                                        name: c.name || c.title || "", 
                                        url: chapterUrl, 
                                        releaseTime: c.releaseTime || c.date || null 
                                    };
                                });
                            }
                            return { chapters: chapters, totalPages: totalPages, currentPage: page };
                        });
                    });
                }
                return Promise.resolve({ chapters: [], totalPages: 1, currentPage: page });
            };
            
            wrapper.getChapterPageCount = function(url) {
                if (typeof plugin.parseNovel === 'function') {
                    var pathUrl = extractPathUrl(url);
                    return getCachedParseNovel(pathUrl).then(function(novel) {
                        // Only return totalPages > 1 if source actually has parsePage function
                        var hasPagination = typeof plugin.parsePage === 'function' && novel && novel.totalPages > 1;
                        return hasPagination ? novel.totalPages : 1;
                    });
                }
                return Promise.resolve(1);
            };
            
            // Check if source supports pagination
            wrapper.supportsPagination = function(url) {
                if (typeof plugin.parsePage !== 'function') {
                    return Promise.resolve(false);
                }
                if (typeof plugin.parseNovel === 'function') {
                    var pathUrl = extractPathUrl(url);
                    return getCachedParseNovel(pathUrl).then(function(novel) {
                        return novel && novel.totalPages > 1;
                    });
                }
                return Promise.resolve(false);
            };

            wrapper.getChapterContent = function(url) {
                if (typeof plugin.parseChapter === 'function') {
                    var pathUrl = extractPathUrl(url);
                    return Promise.resolve(plugin.parseChapter(pathUrl)).then(function(content) {
                        var text = typeof content === 'string' ? content : (content.text || "");
                        // Remove newlines, carriage returns, and tabs without regex
                        return text.split('\n').join('').split('\r').join('').split('\t').join('');
                    });
                }
                return Promise.resolve("");
            };

            return wrapper;
        }
        globalThis.wrapPlugin = wrapPlugin;
    """.trimIndent()
}
