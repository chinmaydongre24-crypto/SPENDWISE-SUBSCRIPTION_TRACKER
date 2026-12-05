"use strict";

window.SPENDWISE_CONFIG = Object.freeze({
    apiBaseUrl: window.SPENDWISE_API_BASE_URL
        || (window.location.port === "5500" ? "http://localhost:8080" : "")
});
