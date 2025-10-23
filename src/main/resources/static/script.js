const form = document.getElementById('shortenForm');
const longUrlInput = document.getElementById('longUrl');
const customKeyInput = document.getElementById('customKey');
const submitBtn = document.getElementById('submitBtn');
const btnText = document.getElementById('btnText');
const resultContainer = document.getElementById('resultContainer');
const resultLabel = document.getElementById('resultLabel');
const resultUrl = document.getElementById('resultUrl');
const copyBtn = document.getElementById('copyBtn');

const SHORT_KEY_LENGTH = 7;
const ALPHANUMERIC_REGEX = /^[a-zA-Z0-9]+$/;

form.addEventListener('submit', async (e) => {
    e.preventDefault();

    const longUrl = longUrlInput.value.trim();
    const customKey = customKeyInput.value.trim();

    // Clear previous error states
    longUrlInput.classList.remove('error-input');
    customKeyInput.classList.remove('error-input');

    // Validate long URL
    if (!longUrl) {
        showError('Please enter a URL');
        longUrlInput.classList.add('error-input');
        return;
    }

    if (!isValidUrl(longUrl)) {
        showError('Please enter a valid URL (must start with http:// or https://)');
        longUrlInput.classList.add('error-input');
        return;
    }

    // Validate custom key if provided
    if (customKey) {
        if (customKey.length !== SHORT_KEY_LENGTH) {
            showError(`Custom key must be exactly ${SHORT_KEY_LENGTH} characters long`);
            customKeyInput.classList.add('error-input');
            return;
        }

        if (!ALPHANUMERIC_REGEX.test(customKey)) {
            showError('Custom key must contain only letters and numbers (a-z, A-Z, 0-9)');
            customKeyInput.classList.add('error-input');
            return;
        }
    }

    await shortenUrl(longUrl, customKey);
});

async function shortenUrl(longUrl, customKey) {
    // Show loading state
    submitBtn.disabled = true;
    btnText.innerHTML = '<span class="loading"></span>';
    resultContainer.classList.remove('show');

    try {
        const response = await fetch('/api/v1/shorten', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                longUrl: longUrl,
                customKey: customKey || null
            })
        });

        const data = await response.json();

        if (response.ok) {
            showSuccess(data.shortUrl);
            // Clear form on success
            form.reset();
        } else {
            showError(data.message || 'Failed to shorten URL');
            // Highlight custom key input if it's a duplicate key error
            if (data.message && data.message.includes('already exists')) {
                customKeyInput.classList.add('error-input');
            }
        }
    } catch (error) {
        showError('Network error. Please check if the server is running.');
    } finally {
        // Reset button state
        submitBtn.disabled = false;
        btnText.textContent = 'Shorten URL';
    }
}

function showSuccess(shortUrl) {
    resultContainer.className = 'result-container success show';
    resultLabel.textContent = 'Your shortened URL:';
    resultUrl.textContent = shortUrl;
    copyBtn.style.display = 'block';
    copyBtn.textContent = 'Copy';
    copyBtn.classList.remove('copied');
}

function showError(message) {
    resultContainer.className = 'result-container error show';
    resultLabel.textContent = 'Error:';
    resultUrl.innerHTML = `<span class="error-message">${message}</span>`;
    copyBtn.style.display = 'none';
}

function copyToClipboard() {
    const text = resultUrl.textContent;

    navigator.clipboard.writeText(text).then(() => {
        copyBtn.textContent = 'Copied!';
        copyBtn.classList.add('copied');

        setTimeout(() => {
            copyBtn.textContent = 'Copy';
            copyBtn.classList.remove('copied');
        }, 2000);
    }).catch(() => {
        alert('Failed to copy to clipboard');
    });
}

function isValidUrl(string) {
    try {
        const url = new URL(string);
        return url.protocol === 'http:' || url.protocol === 'https:';
    } catch (_) {
        return false;
    }
}