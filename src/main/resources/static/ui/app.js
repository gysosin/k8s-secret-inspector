const state = {
    username: '',
    password: '',
};

const authForm = document.getElementById('auth-form');
const queryForm = document.getElementById('query-form');
const resultEl = document.getElementById('result');
const endpointEl = document.getElementById('resolved-endpoint');
const authStatusEl = document.getElementById('auth-status');

authForm.addEventListener('submit', (event) => {
    event.preventDefault();
    state.username = document.getElementById('username').value.trim();
    state.password = document.getElementById('password').value.trim();
    authStatusEl.textContent = state.username && state.password
        ? `Credentials cached for ${state.username}`
        : 'Username and password are required for API calls.';
});

queryForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (!state.username || !state.password) {
        authStatusEl.textContent = 'Set credentials before calling the API.';
        return;
    }

    const namespace = document.getElementById('namespace').value.trim();
    const name = document.getElementById('name').value.trim();
    const allNamespaces = document.getElementById('all-namespaces').checked;

    const params = new URLSearchParams();
    if (allNamespaces) {
        params.append('allNamespaces', 'true');
    } else if (namespace) {
        params.append('namespace', namespace);
    }
    if (name) {
        params.append('name', name);
    }

    const query = params.toString();
    const endpoint = query ? `/api/secrets?${query}` : '/api/secrets';
    endpointEl.textContent = endpoint;

    try {
        const response = await fetch(endpoint, {
            headers: {
                Authorization: `Basic ${btoa(`${state.username}:${state.password}`)}`,
            },
        });
        const payload = await response.text();
        resultEl.textContent = formatResponse(response, payload);
    } catch (error) {
        resultEl.textContent = `Request failed: ${error.message}`;
    }
});

function formatResponse(response, payload) {
    let parsed;
    try {
        parsed = JSON.parse(payload);
    } catch {
        return payload || 'No content';
    }
    const decorated = {
        status: response.status,
        statusText: response.statusText,
        data: parsed,
    };
    return JSON.stringify(decorated, null, 2);
}
