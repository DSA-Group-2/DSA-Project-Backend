const API_URL = "/dsaApp/user";
const REGISTER_PATH = "/register";

async function register() {
    const username = document.getElementById("name").value.trim();
    const email = document.getElementById("mail").value.trim();
    const password = document.getElementById("pass").value;
    const errM = document.getElementById("registerError");
    errM.textContent = "";

    if (!username || !email || !password)
    {
        errM.textContent = "Rellena todos los campos, por favor";
        return;
    }

    if (!document.getElementById("mail").checkValidity())
    {
        errM.textContent = "El correo electrónico no es válido";
        return;
    }

    try
    {
        const response = await fetch(API_URL + REGISTER_PATH, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username, email, password })
        });

        if (response.ok)
        {
            window.location.href = "index2.html";
        }
        else if (response.status === 409)
        {
            errM.textContent = "Ese usuario ya existe";
        }

        else
        {
            errM.textContent = "Error al registrar (" + response.status + ")";
        }

    }
    catch (e)
    {
        errM.textContent = "No se pudo conectar con la API";
    }
}

document.getElementById("registerBtn").addEventListener("click", register);

