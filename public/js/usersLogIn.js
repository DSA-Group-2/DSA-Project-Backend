
const API_URL = "/dsaApp/user";
const LOGIN_PATH = "/login";

async function login() {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;
    const errormessage = document.getElementById("loginError");

    errormessage.textContent = "";

    if (!username || !password)
    {
        errormessage.textContent = "Rellena usuario y contraseña";
        return;
    }

    try {
        const response = await fetch(API_URL + LOGIN_PATH, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, password })
        });

        if (response.ok)
        {
            const datos = await response.json();

            sessionStorage.setItem("nif", datos.username);
            sessionStorage.setItem("usuario", datos.username);

            mostrarMenu();
        }

        else if (response.status === 401)
        {
            errormessage.textContent =
                "Usuario o contraseña incorrectos";
        }

        else
        {
            errormessage.textContent =
                `Error del servidor (${response.status})`;
        }

    } catch (e) {
        errormessage.textContent =
            "No se pudo conectar con la API";
    }
}

// Mostrar menu principal

function mostrarMenu()
{
    document.getElementById("nombreJugador").textContent =
        sessionStorage.getItem("usuario");

    document.getElementById("playersBox").style.display = "none";
    document.getElementById("app").style.display = "block";
    document.getElementById("loginBox").style.display = "none";

    document.body.className = "shop";
}

// Mostrar jugadores

function mostrarJugadores()
{
    document.getElementById("app").style.display = "none";
    document.getElementById("playersBox").style.display = "block";

    fetchUsers("/", "users");
}

// Cerrar sesion

function cerrarSesion()
{
    sessionStorage.removeItem("nif");
    sessionStorage.removeItem("usuario");

    window.location.replace("index2.html");
}

// Cargar usuarios

async function fetchUsers(path, containerId) {
    const container = document.getElementById(containerId);

    try {
        const response = await fetch(API_URL + path);

        if (!response.ok) {
            throw new Error(`Error HTTP: ${response.status}`);
        }

        const data = await response.json();

        container.innerHTML = "";

        Object.values(data).forEach(user => {
            const card = document.createElement('div');

            card.classList.add('track-card');

            const nombre = document.createElement("p");

            nombre.textContent = user.username || "Usuario";

            card.appendChild(nombre);

            container.appendChild(card);
        });

    } catch (error) {
        console.error("Error al cargar usuarios:", error);

        container.textContent =
            "No se pudo conectar con la API";
    }
}

// Botones

document.getElementById("loginBtn")
    .addEventListener("click", login);

document.getElementById("goRegisterBtn")
    .addEventListener("click", () => {
        window.location.href = "index3.html";
    });

document.getElementById("playersBtn")
    .addEventListener("click", mostrarJugadores);

document.getElementById("backBtn")
    .addEventListener("click", mostrarMenu);

document.getElementById("logoutBtn")
    .addEventListener("click", cerrarSesion);

// Si ya hay una sesion iniciada

if (sessionStorage.getItem("nif"))
{
    mostrarMenu();
}
