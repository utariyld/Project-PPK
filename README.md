# UKM KSR Logistics Management System

Sistem manajemen logistik dan penjadwalan jaga medis untuk UKM KSR (Unit Kegiatan Mahasiswa Korps Sukarela).

## 🚀 Fitur Utama

### 1. Manajemen Pengguna
- **Registrasi & Login**: Sistem autentikasi dengan JWT token
- **Profil Pengguna**: Kelola profil, ganti password, hapus akun
- **Role-based Access**: Admin, Member, dan Logistics Officer dengan hak akses berbeda

### 2. Manajemen Data Barang
- **CRUD Inventaris**: Tambah, ubah, hapus, dan pencarian data inventaris
- **Kategori Barang**: Alat medis, logistik, seragam, perlengkapan kegiatan
- **Status Barang**: Tersedia, dipinjam, rusak, hilang, dalam perawatan
- **Pencarian & Filter**: Cari berdasarkan nama, kode, kategori

### 3. Sistem Peminjaman & Pengembalian
- **Pengajuan Peminjaman**: Member dapat mengajukan peminjaman barang
- **Persetujuan**: Admin/Logistics Officer menyetujui atau menolak
- **Tracking**: Riwayat peminjaman dan status pengembalian
- **Notifikasi Overdue**: Deteksi keterlambatan pengembalian

### 4. Penjadwalan Jaga Medis 🩺
- **Buat Jadwal**: Tentukan jadwal jaga berdasarkan tanggal, waktu, lokasi
- **Assignment**: Plot anggota secara manual ke dalam jadwal
- **Konfirmasi**: Anggota dapat mengkonfirmasi atau menolak penugasan
- **Check-in/Check-out**: Sistem absensi untuk jaga medis
- **Kalender View**: Tampilan jadwal mingguan/bulanan

### 5. Dashboard Statistik
- **Admin Dashboard**: Visualisasi data inventaris dan kegiatan
- **User Dashboard**: Informasi personal peminjaman dan jadwal jaga
- **Laporan**: Statistik bulanan dan trends

## 🛠️ Teknologi

- **Backend**: Java 17, Spring Boot 3.2.0
- **Security**: Spring Security dengan JWT Authentication
- **Database**: H2 (development), PostgreSQL (production)
- **Documentation**: OpenAPI 3 (Swagger)
- **Build Tool**: Maven

## 📋 Prerequisites

- Java 17 atau lebih tinggi
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

## 🚀 Instalasi & Menjalankan

### 1. Clone Repository
```bash
git clone <repository-url>
cd logistics-management
```

### 2. Build Project
```bash
mvn clean install
```

### 3. Jalankan Aplikasi
```bash
mvn spring-boot:run
```

Aplikasi akan berjalan di `http://localhost:8080`

### 4. Akses API Documentation
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api/api-docs`

### 5. H2 Database Console (Development)
- URL: `http://localhost:8080/api/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## 📚 API Endpoints

### Authentication
- `POST /api/auth/register` - Registrasi pengguna baru
- `POST /api/auth/login` - Login pengguna

### User Management
- `GET /api/users/profile` - Profil pengguna saat ini
- `PUT /api/users/profile` - Update profil
- `PUT /api/users/change-password` - Ganti password
- `DELETE /api/users/account` - Hapus akun

### Item Management
- `GET /api/items` - Daftar semua barang
- `POST /api/items` - Tambah barang baru (Admin/Logistics Officer)
- `GET /api/items/{id}` - Detail barang
- `PUT /api/items/{id}` - Update barang (Admin/Logistics Officer)
- `DELETE /api/items/{id}` - Hapus barang (Admin/Logistics Officer)
- `GET /api/items/available` - Barang yang tersedia

### Borrowing Management
- `POST /api/borrowing/request` - Ajukan peminjaman
- `PUT /api/borrowing/approve/{id}` - Setujui peminjaman (Admin/Logistics Officer)
- `PUT /api/borrowing/return/{id}` - Proses pengembalian (Admin/Logistics Officer)
- `GET /api/borrowing/my-borrowings` - Riwayat peminjaman pengguna
- `GET /api/borrowing/overdue` - Peminjaman terlambat

### Medical Duty Management
- `POST /api/medical-duty/schedules` - Buat jadwal jaga (Admin/Logistics Officer)
- `GET /api/medical-duty/schedules` - Daftar jadwal jaga
- `POST /api/medical-duty/schedules/{id}/assign` - Assign anggota (Admin/Logistics Officer)
- `PUT /api/medical-duty/assignments/{id}/confirm` - Konfirmasi penugasan
- `PUT /api/medical-duty/assignments/{id}/checkin` - Check-in jaga
- `PUT /api/medical-duty/assignments/{id}/checkout` - Check-out jaga

### Dashboard
- `GET /api/dashboard/admin` - Dashboard admin (Admin only)
- `GET /api/dashboard/user` - Dashboard pengguna

## 🔐 Authentication

API menggunakan JWT (JSON Web Token) untuk autentikasi. Setelah login berhasil, sertakan token dalam header:

```
Authorization: Bearer <your-jwt-token>
```

## 👥 Roles & Permissions

### ADMIN
- Akses penuh ke semua fitur
- Kelola pengguna, inventaris, peminjaman, jadwal jaga
- Akses dashboard admin

### LOGISTICS_OFFICER
- Kelola inventaris dan peminjaman
- Kelola jadwal jaga medis
- Tidak dapat mengelola pengguna

### MEMBER
- Ajukan peminjaman barang
- Lihat jadwal jaga dan konfirmasi penugasan
- Akses dashboard personal

## 📊 Database Schema

### Users
- id, username, email, password, full_name, phone_number, student_id, date_of_birth, address, role, is_active, profile_picture_url

### Items
- id, item_code, name, description, category, status, quantity, available_quantity, unit_price, purchase_date, supplier, location, image_url, notes

### Borrowing Records
- id, borrower_id, item_id, quantity, borrowed_at, expected_return_at, returned_at, returned_quantity, status, notes, return_notes, approved_by, returned_to

### Medical Duty Schedules
- id, title, description, start_time, end_time, location, status, priority, required_members, notes, created_by

### Medical Duty Assignments
- id, schedule_id, assigned_member_id, status, assigned_at, confirmed_at, check_in_time, check_out_time, notes, assigned_by

## 🧪 Testing

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify
```

## 📝 Configuration

### Application Properties
Konfigurasi utama ada di `src/main/resources/application.yml`:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: password

jwt:
  secret: "your-secret-key"
  expiration: 86400000 # 24 hours
```

### Production Configuration
Untuk production, gunakan PostgreSQL dan update konfigurasi database.

## 📈 Monitoring

- Health Check: `GET /api/actuator/health`
- Metrics: `GET /api/actuator/metrics`

## 🤝 Contributing

1. Fork repository
2. Buat feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push ke branch (`git push origin feature/AmazingFeature`)
5. Buat Pull Request

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

## 📞 Contact

UKM KSR Development Team - dev@ukmksr.ac.id

Project Link: [https://github.com/ukmksr/logistics-management](https://github.com/ukmksr/logistics-management)

## 🙏 Acknowledgments

- Spring Boot Team
- UKM KSR Community
- All contributors and testers