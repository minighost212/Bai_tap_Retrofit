const express = require('express');
const mysql = require('mysql2');
const cors = require('cors');

const app = express();

app.use(cors());
app.use(express.json());

// log request
app.use((req, res, next) => {
    console.log(`${new Date().toLocaleString()} - ${req.method} ${req.url}`);
    next();
});

// 🔥 FIX lỗi Cannot GET /
app.get('/', (req, res) => {
    res.send('Server Node.js đang chạy OK 🚀');
});

// kết nối MySQL
const db = mysql.createConnection({
    host: 'localhost',
    user: 'root',
    password: '123456',
    database: 'ltdd',
    port: 3306
});

db.connect(err => {
    if (err) {
        console.error('Lỗi MySQL:', err.message);
        return;
    }
    console.log('Kết nối MySQL thành công');
});

// API
app.get('/users', (req, res) => {
    db.query('SELECT * FROM users', (err, result) => {
        if (err) return res.status(500).json({ error: err.message });
        res.json(result);
    });
});

app.post('/users', (req, res) => {
    const { name, email } = req.body;

    db.query(
        'INSERT INTO users (name, email) VALUES (?, ?)',
        [name, email],
        (err, result) => {
            if (err) return res.status(500).json({ error: err.message });
            res.json({ message: 'Thêm thành công' });
        }
    );
});

app.put('/users/:id', (req, res) => {
    const { id } = req.params;
    const { name, email } = req.body;

    db.query(
        'UPDATE users SET name=?, email=? WHERE id=?',
        [name, email, id],
        (err) => {
            if (err) return res.status(500).json({ error: err.message });
            res.json({ message: 'Cập nhật thành công' });
        }
    );
});

app.delete('/users/:id', (req, res) => {
    const { id } = req.params;

    db.query(
        'DELETE FROM users WHERE id=?',
        [id],
        (err) => {
            if (err) return res.status(500).json({ error: err.message });
            res.json({ message: 'Xóa thành công' });
        }
    );
});

app.listen(3000, '0.0.0.0', () => {
    console.log('Server chạy tại http://192.168.1.14:3000');
});