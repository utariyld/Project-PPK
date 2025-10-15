-- Initial data for UKM KSR Logistics Management System

-- Insert default admin user
-- Password: admin123 (BCrypt encoded)
INSERT INTO users (username, email, password, full_name, phone_number, student_id, role, is_active, created_at, updated_at) VALUES
('admin', 'admin@ukmksr.ac.id', '$2a$10$9QhZJQQJ5QJ5QJ5QJ5QJ5O9QhZJQQJ5QJ5QJ5QJ5QJ5QJ5QJ5QJ5Q', 'Administrator', '081234567890', 'ADM001', 'ADMIN', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('logistics', 'logistics@ukmksr.ac.id', '$2a$10$9QhZJQQJ5QJ5QJ5QJ5QJ5O9QhZJQQJ5QJ5QJ5QJ5QJ5QJ5QJ5QJ5Q', 'Petugas Logistik', '081234567891', 'LOG001', 'LOGISTICS_OFFICER', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('member1', 'member1@ukmksr.ac.id', '$2a$10$9QhZJQQJ5QJ5QJ5QJ5QJ5O9QhZJQQJ5QJ5QJ5QJ5QJ5QJ5QJ5QJ5Q', 'Anggota Satu', '081234567892', 'MBR001', 'MEMBER', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('member2', 'member2@ukmksr.ac.id', '$2a$10$9QhZJQQJ5QJ5QJ5QJ5QJ5O9QhZJQQJ5QJ5QJ5QJ5QJ5QJ5QJ5QJ5Q', 'Anggota Dua', '081234567893', 'MBR002', 'MEMBER', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample items
INSERT INTO items (item_code, name, description, category, status, quantity, available_quantity, unit_price, purchase_date, supplier, location, created_at, updated_at) VALUES
-- Medical Equipment
('MED001', 'Tensimeter Digital', 'Alat pengukur tekanan darah digital', 'MEDICAL_EQUIPMENT', 'AVAILABLE', 5, 5, 250000.00, '2024-01-15', 'PT Medika Jaya', 'Gudang Medis', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('MED002', 'Stetoskop', 'Stetoskop untuk pemeriksaan jantung dan paru', 'MEDICAL_EQUIPMENT', 'AVAILABLE', 10, 8, 150000.00, '2024-01-20', 'PT Medika Jaya', 'Gudang Medis', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('MED003', 'Termometer Digital', 'Termometer digital untuk mengukur suhu tubuh', 'MEDICAL_EQUIPMENT', 'AVAILABLE', 15, 12, 75000.00, '2024-02-01', 'PT Medika Jaya', 'Gudang Medis', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('MED004', 'P3K Kit', 'Kotak P3K lengkap dengan obat-obatan dasar', 'MEDICAL_EQUIPMENT', 'AVAILABLE', 8, 6, 300000.00, '2024-02-10', 'PT Medika Jaya', 'Gudang Medis', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('MED005', 'Brancard Lipat', 'Tandu lipat untuk evakuasi medis', 'MEDICAL_EQUIPMENT', 'AVAILABLE', 3, 2, 1500000.00, '2024-01-25', 'PT Medika Jaya', 'Gudang Medis', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Logistics
('LOG001', 'Tenda Dome 4 Orang', 'Tenda untuk kegiatan outdoor', 'LOGISTICS', 'AVAILABLE', 12, 10, 800000.00, '2024-01-10', 'PT Outdoor Gear', 'Gudang Logistik', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('LOG002', 'Sleeping Bag', 'Kantong tidur untuk camping', 'LOGISTICS', 'AVAILABLE', 20, 18, 200000.00, '2024-01-12', 'PT Outdoor Gear', 'Gudang Logistik', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('LOG003', 'Kompor Portable', 'Kompor gas portable untuk masak outdoor', 'LOGISTICS', 'AVAILABLE', 8, 7, 350000.00, '2024-01-18', 'PT Outdoor Gear', 'Gudang Logistik', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('LOG004', 'Lampu Emergency', 'Lampu darurat LED dengan baterai', 'LOGISTICS', 'AVAILABLE', 25, 22, 125000.00, '2024-02-05', 'PT Elektronik Jaya', 'Gudang Logistik', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Uniforms
('UNI001', 'Seragam PDH Putra L', 'Seragam Pakaian Dinas Harian Putra ukuran L', 'UNIFORM', 'AVAILABLE', 15, 12, 450000.00, '2024-01-05', 'PT Garmen Nusantara', 'Gudang Seragam', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('UNI002', 'Seragam PDH Putri M', 'Seragam Pakaian Dinas Harian Putri ukuran M', 'UNIFORM', 'AVAILABLE', 12, 10, 450000.00, '2024-01-05', 'PT Garmen Nusantara', 'Gudang Seragam', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('UNI003', 'Topi PDH', 'Topi untuk seragam PDH', 'UNIFORM', 'AVAILABLE', 30, 25, 85000.00, '2024-01-08', 'PT Garmen Nusantara', 'Gudang Seragam', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('UNI004', 'Sepatu PDL', 'Sepatu Pakaian Dinas Lapangan', 'UNIFORM', 'AVAILABLE', 20, 16, 320000.00, '2024-01-15', 'PT Garmen Nusantara', 'Gudang Seragam', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

-- Event Equipment
('EVT001', 'Sound System Portable', 'Sound system untuk acara outdoor', 'EVENT_EQUIPMENT', 'AVAILABLE', 2, 2, 2500000.00, '2024-02-01', 'PT Audio Visual', 'Gudang Acara', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('EVT002', 'Proyektor LCD', 'Proyektor untuk presentasi', 'EVENT_EQUIPMENT', 'AVAILABLE', 3, 3, 3500000.00, '2024-02-03', 'PT Audio Visual', 'Gudang Acara', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('EVT003', 'Layar Proyektor', 'Layar proyektor portable', 'EVENT_EQUIPMENT', 'AVAILABLE', 3, 3, 750000.00, '2024-02-03', 'PT Audio Visual', 'Gudang Acara', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('EVT004', 'Meja Lipat', 'Meja lipat untuk acara', 'EVENT_EQUIPMENT', 'AVAILABLE', 20, 18, 185000.00, '2024-01-28', 'PT Furniture Praktis', 'Gudang Acara', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('EVT005', 'Kursi Lipat', 'Kursi lipat untuk acara', 'EVENT_EQUIPMENT', 'AVAILABLE', 50, 45, 95000.00, '2024-01-28', 'PT Furniture Praktis', 'Gudang Acara', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample medical duty schedules
INSERT INTO medical_duty_schedules (title, description, start_time, end_time, location, status, priority, required_members, notes, created_by, created_at, updated_at) VALUES
('Jaga Medis Kampus A', 'Jaga medis rutin di Kampus A', '2024-10-20 08:00:00', '2024-10-20 16:00:00', 'Kampus A - Posko Medis', 'SCHEDULED', 'NORMAL', 2, 'Jaga medis rutin setiap hari kerja', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Jaga Medis Kampus B', 'Jaga medis rutin di Kampus B', '2024-10-20 08:00:00', '2024-10-20 16:00:00', 'Kampus B - Posko Medis', 'SCHEDULED', 'NORMAL', 2, 'Jaga medis rutin setiap hari kerja', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Jaga Medis Weekend', 'Jaga medis akhir pekan', '2024-10-19 09:00:00', '2024-10-19 15:00:00', 'Kampus A - Posko Medis', 'SCHEDULED', 'HIGH', 3, 'Jaga medis weekend dengan anggota lebih banyak', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Standby Event Olahraga', 'Standby medis untuk event olahraga mahasiswa', '2024-10-25 07:00:00', '2024-10-25 17:00:00', 'Lapangan Olahraga', 'SCHEDULED', 'HIGH', 4, 'Event olahraga memerlukan standby medis penuh', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pelatihan P3K', 'Pelatihan P3K untuk anggota baru', '2024-10-30 13:00:00', '2024-10-30 17:00:00', 'Ruang Training', 'SCHEDULED', 'URGENT', 1, 'Pelatihan wajib untuk anggota baru', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample medical duty assignments
INSERT INTO medical_duty_assignments (schedule_id, assigned_member_id, status, assigned_at, assigned_by, notes, created_at, updated_at) VALUES
(1, 3, 'CONFIRMED', '2024-10-15 10:00:00', 1, 'Anggota berpengalaman untuk jaga rutin', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 4, 'ASSIGNED', '2024-10-15 10:05:00', 1, 'Anggota pendamping', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 4, 'CONFIRMED', '2024-10-15 10:10:00', 1, 'Jaga di kampus B', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 3, 'CONFIRMED', '2024-10-15 10:15:00', 1, 'Koordinator jaga weekend', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 3, 'ASSIGNED', '2024-10-15 10:20:00', 1, 'Standby event olahraga', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 4, 'ASSIGNED', '2024-10-15 10:25:00', 1, 'Standby event olahraga', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample borrowing records
INSERT INTO borrowing_records (borrower_id, item_id, quantity, borrowed_at, expected_return_at, status, notes, approved_by, created_at, updated_at) VALUES
(3, 2, 2, '2024-10-10 09:00:00', '2024-10-17 17:00:00', 'ACTIVE', 'Untuk kegiatan pelatihan P3K', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 6, 1, '2024-10-12 14:00:00', '2024-10-19 14:00:00', 'ACTIVE', 'Camping weekend', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 9, 1, '2024-10-08 10:00:00', '2024-10-15 10:00:00', 'RETURNED', 'Acara pelantikan', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 14, 2, '2024-10-14 11:00:00', '2024-10-21 11:00:00', 'PENDING', 'Untuk acara seminar', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Update returned borrowing record
UPDATE borrowing_records SET returned_at = '2024-10-14 16:00:00', returned_quantity = 1, status = 'RETURNED', returned_to = 2, return_notes = 'Barang dikembalikan dalam kondisi baik' WHERE id = 3;