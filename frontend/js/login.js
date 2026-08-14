const API_BASE = "http://localhost:8080/employee-leave-hub/api";

const loginForm = document.getElementById("loginForm");
const emailInput = document.getElementById("email");
const passwordInput = document.getElementById("password");
const loginMessage = document.getElementById("loginMessage");

loginForm.addEventListener("submit", async (event) => {

    event.preventDefault();

    loginMessage.textContent = "";

    const email = emailInput.value.trim();
    const password = passwordInput.value;

    if (!email || !password) {
        loginMessage.textContent =
            "Completează emailul și parola.";
        return;
    }

    try {

        const response = await fetch(
            `${API_BASE}/auth/login`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    email: email,
                    password: password
                })
            }
        );

        if (!response.ok) {

            let message = "Autentificare eșuată.";

            try {
                const errorData = await response.json();

                if (errorData.message) {
                    message = errorData.message;
                }
            } catch {
                message = await response.text();
            }

            throw new Error(message);
        }

        const user = await response.json();

        sessionStorage.setItem(
            "currentUser",
            JSON.stringify(user)
        );

        if (user.role === "DEPT_RESP") {
            window.location.href = "manager.html";
            return;
        }

        if (user.role === "ADMIN") {
            alert("Dashboard-ul ADMIN îl vom adăuga în pasul următor.");
            return;
        }

        window.location.href = "index.html";

    } catch (error) {

        loginMessage.textContent = error.message;

        console.error(error);
    }
});