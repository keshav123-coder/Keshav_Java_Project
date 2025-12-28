const API_BASE = '/api';

const API = {
    async request(endpoint, method, body) {
        const options = {
            method,
            headers: {
                'Content-Type': 'application/json'
            }
        };
        if (body) options.body = JSON.stringify(body);

        const res = await fetch(`${API_BASE}${endpoint}`, options);

        let data;
        const contentType = res.headers.get("content-type");
        if (contentType && contentType.includes("application/json")) {
            data = await res.json();
        } else {
            const text = await res.text();
            // If not JSON, but status is ok, we have a problem.
            // If status is error, we might have an error page.
            console.error('Non-JSON response:', text);
            throw new Error(`Server returned non-JSON response (${res.status}): ${text.substring(0, 50)}...`);
        }

        if (!res.ok) {
            throw new Error(data.error || 'Request failed');
        }
        return data;
    },

    login: (username, password) => API.request('/login', 'POST', { username, password }),
    register: (username, password, name) => API.request('/register', 'POST', { username, password, name }),
    getProfile: (username) => API.request(`/profile?username=${username}`, 'GET'),
    getHotels: () => API.request('/hotels', 'GET'),
    getRooms: (hotelId) => API.request(`/rooms?hotelId=${hotelId}`, 'GET'),
    generateOtp: (mobile) => API.request('/otp/generate', 'POST', { mobile }),
    verifyOtp: (mobile, otp) => API.request('/otp/verify', 'POST', { mobile, otp }),
    bookRoom: (bookingData) => API.request('/book', 'POST', bookingData)
};
