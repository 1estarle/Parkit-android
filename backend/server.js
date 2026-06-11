const express = require('express');
const bodyParser = require('body-parser');
const cors = require('cors');
const { spots: initialSpots } = require('./initial_data');

const app = express();
const PORT = 3000;

app.use(cors());
app.use(bodyParser.json());

// Base de datos en memoria
let users = [];
let spots = [...initialSpots];
let bookings = [];

console.log("🛠️ Inicializando servidor Parkit...");

// --- ENDPOINTS ---

// Login
app.post('/api/auth/login', (req, res) => {
    const { email, password } = req.body;
    console.log(`👤 Intento de login: ${email}`);

    // Simulación de validación
    const role = email.includes('arrendador') ? 'arrendador' : 'cliente';
    const name = email.split('@')[0].charAt(0).toUpperCase() + email.split('@')[0].slice(1);

    res.json({
        id: "user_" + Date.now(),
        name: name,
        email: email,
        role: role,
        avatar: `https://ui-avatars.com/api/?name=${name}&background=2563EB&color=fff`,
        token: "jwt_token_demo_" + Math.random().toString(36).substring(7)
    });
});

// Estacionamientos
app.get('/api/spots', (req, res) => {
    console.log("📍 Consultando estacionamientos");
    res.json(spots);
});

app.post('/api/spots', (req, res) => {
    const newSpot = {
        ...req.body,
        id: "spot_" + Date.now(),
        rating: 5.0,
        reviews: 0
    };
    spots.push(newSpot);
    console.log(`🆕 Nuevo espacio publicado: ${newSpot.title}`);
    res.status(201).json(newSpot);
});

// Reservas
app.get('/api/bookings/:userId', (req, res) => {
    const userId = req.params.userId;
    const userBookings = bookings.filter(b => b.userId === userId);
    res.json(userBookings);
});

app.post('/api/bookings', (req, res) => {
    const booking = {
        ...req.body,
        id: Math.floor(Math.random() * 10000),
        status: 'active'
    };
    bookings.push(booking);
    console.log(`📅 Nueva reserva creada para el spot: ${booking.spotTitle}`);
    res.status(201).json(booking);
});

app.listen(PORT, '0.0.0.0', () => {
    console.log(`✅ Servidor Parkit escuchando en http://localhost:${PORT}`);
    console.log(`🌐 Acceso desde el emulador: http://10.0.2.2:${PORT}`);
});
