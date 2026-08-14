-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Gazdă: 127.0.0.1
-- Timp de generare: aug. 14, 2026 la 05:34 PM
-- Versiune server: 10.4.32-MariaDB
-- Versiune PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Bază de date: `employee_leave_hub`
--

-- --------------------------------------------------------

--
-- Structură tabel pentru tabel `attachment`
--

CREATE TABLE `attachment` (
  `attachment_id` int(11) NOT NULL,
  `leave_request_id` int(11) NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_path` varchar(500) NOT NULL,
  `uploaded_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Eliminarea datelor din tabel `attachment`
--

INSERT INTO `attachment` (`attachment_id`, `leave_request_id`, `file_name`, `file_path`, `uploaded_at`) VALUES
(1, 4, 'certificat-medical.pdf', 'uploads/certificat-medical.pdf', '2026-08-12 20:18:54'),
(2, 7, 'certificat-medical-ioana.pdf', 'uploads/certificat-medical-ioana.pdf', '2026-08-12 20:31:25'),
(3, 8, 'certificat-medical-maria.pdf', 'uploads/certificat-medical-maria.pdf', '2026-08-12 20:42:13'),
(4, 13, 'Asset Complaint Hub.pdf', 'uploads/Asset Complaint Hub.pdf', '2026-08-13 21:20:39');

-- --------------------------------------------------------

--
-- Structură tabel pentru tabel `department`
--

CREATE TABLE `department` (
  `dept_id` int(11) NOT NULL,
  `department_name` varchar(100) NOT NULL,
  `max_absent_employees` int(11) NOT NULL,
  `manager_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Eliminarea datelor din tabel `department`
--

INSERT INTO `department` (`dept_id`, `department_name`, `max_absent_employees`, `manager_id`) VALUES
(1, 'IT', 2, 1),
(2, 'Human Resources', 1, NULL),
(3, 'Finance', 2, NULL);

-- --------------------------------------------------------

--
-- Structură tabel pentru tabel `employee`
--

CREATE TABLE `employee` (
  `empl_id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `role` varchar(20) NOT NULL,
  `dept_id` int(11) DEFAULT NULL,
  `annual_leave_days` int(11) NOT NULL DEFAULT 21,
  `available_leave_days` int(11) NOT NULL DEFAULT 21,
  `password_hash` varchar(255) DEFAULT NULL,
  `password_salt` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Eliminarea datelor din tabel `employee`
--

INSERT INTO `employee` (`empl_id`, `name`, `email`, `role`, `dept_id`, `annual_leave_days`, `available_leave_days`, `password_hash`, `password_salt`) VALUES
(1, 'Andrei Popescu', 'andrei.popescu@company.ro', 'DEPT_RESP', 1, 21, 21, '/YCvnuhHxPLA0akh4QQKoJBEZUmXm+rNdps9IcR48pI=', 'vdt5g8s2+AmU6We/4ItDFA=='),
(2, 'Maria Ionescu', 'maria.ionescu@company.ro', 'USER', 1, 21, 11, 'PMKD84W/M14xxZDNLMc0Stqc4cuPdui5yZDbDfvDgZk=', 'hY087JaFYwJBrwpI/tO01Q=='),
(3, 'Alex Marin', 'alex.marin@company.ro', 'USER', 1, 21, 16, 'TUE+nAcSUnWG3cZ70ssonGwsLXDJnRETqyEt/IEUHew=', 'qbSMJ7AXUVQrWiGNHvDTuw=='),
(4, 'Ioana Dumitrescu', 'ioana.dumitrescu@company.ro', 'ADMIN', 2, 21, 21, 'GTLn0yX82r6KdH4j6RS/sjlvDGlXy9PXZc64W0lJKt0=', 'gq35xQdWtvs8kI36ZTeCQQ==');

-- --------------------------------------------------------

--
-- Structură tabel pentru tabel `leave_request`
--

CREATE TABLE `leave_request` (
  `leave_request_id` int(11) NOT NULL,
  `empl_id` int(11) NOT NULL,
  `leave_type_id` int(11) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `working_days` int(11) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'DRAFT',
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ;

--
-- Eliminarea datelor din tabel `leave_request`
--

INSERT INTO `leave_request` (`leave_request_id`, `empl_id`, `leave_type_id`, `start_date`, `end_date`, `working_days`, `status`, `created_at`) VALUES
(1, 2, 1, '2026-08-17', '2026-08-21', 5, 'APPROVED', '2026-08-11 21:38:01'),
(2, 3, 1, '2026-08-24', '2026-08-28', 5, 'CANCELLED', '2026-08-12 00:15:09'),
(3, 3, 1, '2026-09-07', '2026-09-08', 2, 'REJECTED', '2026-08-12 19:29:10'),
(4, 3, 1, '2026-09-14', '2026-09-18', 5, 'APPROVED', '2026-08-12 20:03:06'),
(5, 2, 1, '2026-09-14', '2026-09-18', 5, 'APPROVED', '2026-08-12 20:14:10'),
(6, 1, 1, '2026-09-14', '2026-09-18', 5, 'REJECTED', '2026-08-12 20:15:11'),
(7, 4, 2, '2026-10-05', '2026-10-06', 2, 'APPROVED', '2026-08-12 20:30:47'),
(8, 2, 2, '2026-10-12', '2026-10-13', 2, 'APPROVED', '2026-08-12 20:41:06'),
(9, 3, 1, '2026-10-19', '2026-10-20', 2, 'CANCELLED', '2026-08-12 22:10:38'),
(10, 2, 1, '2026-11-02', '2026-11-03', 2, 'CANCELLED', '2026-08-13 18:16:37'),
(11, 2, 1, '2026-11-02', '2026-11-03', 2, 'CANCELLED', '2026-08-13 18:19:47'),
(12, 2, 1, '2026-11-09', '2026-11-10', 2, 'REJECTED', '2026-08-13 19:57:55'),
(13, 2, 2, '2026-11-16', '2026-11-17', 2, 'APPROVED', '2026-08-13 21:20:39'),
(14, 2, 1, '2026-11-20', '2026-11-21', 1, 'REJECTED', '2026-08-14 15:23:01');

-- --------------------------------------------------------

--
-- Structură tabel pentru tabel `leave_type`
--

CREATE TABLE `leave_type` (
  `leave_type_id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `code` varchar(20) NOT NULL,
  `requires_attachment` tinyint(1) NOT NULL DEFAULT 0,
  `paid` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Eliminarea datelor din tabel `leave_type`
--

INSERT INTO `leave_type` (`leave_type_id`, `name`, `code`, `requires_attachment`, `paid`) VALUES
(1, 'Concediu de odihna', 'CO', 0, 1),
(2, 'Concediu medical', 'CM', 1, 1),
(3, 'Concediu fara plata', 'FP', 0, 0),
(4, 'Evenimente speciale', 'SPECIAL', 0, 1);

-- --------------------------------------------------------

--
-- Structură tabel pentru tabel `leave_workflow`
--

CREATE TABLE `leave_workflow` (
  `workflow_id` int(11) NOT NULL,
  `leave_request_id` int(11) NOT NULL,
  `empl_id` int(11) NOT NULL,
  `old_status` varchar(20) DEFAULT NULL,
  `current_status` varchar(20) NOT NULL,
  `changed_at` datetime NOT NULL DEFAULT current_timestamp(),
  `comment` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Eliminarea datelor din tabel `leave_workflow`
--

INSERT INTO `leave_workflow` (`workflow_id`, `leave_request_id`, `empl_id`, `old_status`, `current_status`, `changed_at`, `comment`) VALUES
(1, 1, 1, 'PENDING', 'APPROVED', '2026-08-11 21:39:33', 'Cerere aprobata'),
(2, 2, 1, 'PENDING', 'APPROVED', '2026-08-12 19:23:56', 'Cerere aprobata.'),
(3, 3, 1, 'PENDING', 'REJECTED', '2026-08-12 19:29:43', 'Cerere respinsa.'),
(4, 2, 1, 'APPROVED', 'CANCELLED', '2026-08-12 19:36:02', 'Cerere anulata.'),
(5, 4, 1, 'PENDING', 'APPROVED', '2026-08-12 20:13:34', 'Cerere aprobata.'),
(6, 5, 1, 'PENDING', 'APPROVED', '2026-08-12 20:14:39', 'Cerere aprobata.'),
(7, 8, 1, 'PENDING', 'APPROVED', '2026-08-12 20:42:23', 'Cerere aprobata.'),
(8, 9, 1, 'PENDING', 'CANCELLED', '2026-08-12 22:17:09', 'Cerere anulata.'),
(9, 7, 1, 'PENDING', 'APPROVED', '2026-08-12 22:25:18', 'Cerere aprobata.'),
(10, 6, 1, 'PENDING', 'REJECTED', '2026-08-12 22:28:46', 'Cerere respinsa.'),
(11, 10, 1, 'PENDING', 'CANCELLED', '2026-08-13 18:17:55', 'Cerere anulata.'),
(12, 11, 1, 'PENDING', 'APPROVED', '2026-08-13 19:45:19', 'Cerere aprobata de Andrei Popescu.'),
(13, 12, 1, 'PENDING', 'REJECTED', '2026-08-13 19:58:33', 'Cerere respinsa de Andrei Popescu.'),
(14, 13, 1, 'PENDING', 'APPROVED', '2026-08-13 21:21:45', 'Cerere aprobata de Andrei Popescu.'),
(15, 11, 2, 'APPROVED', 'CANCELLED', '2026-08-14 15:10:03', 'Cerere anulata de angajat.'),
(16, 14, 1, 'PENDING', 'REJECTED', '2026-08-14 15:25:03', 'Cerere respinsa de Andrei Popescu.');

--
-- Indexuri pentru tabele eliminate
--

--
-- Indexuri pentru tabele `attachment`
--
ALTER TABLE `attachment`
  ADD PRIMARY KEY (`attachment_id`),
  ADD KEY `fk_attachment_request` (`leave_request_id`);

--
-- Indexuri pentru tabele `department`
--
ALTER TABLE `department`
  ADD PRIMARY KEY (`dept_id`),
  ADD KEY `fk_department_manager` (`manager_id`);

--
-- Indexuri pentru tabele `employee`
--
ALTER TABLE `employee`
  ADD PRIMARY KEY (`empl_id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `fk_employee_department` (`dept_id`);

--
-- Indexuri pentru tabele `leave_request`
--
ALTER TABLE `leave_request`
  ADD PRIMARY KEY (`leave_request_id`),
  ADD KEY `fk_leave_request_employee` (`empl_id`),
  ADD KEY `fk_leave_request_type` (`leave_type_id`);

--
-- Indexuri pentru tabele `leave_type`
--
ALTER TABLE `leave_type`
  ADD PRIMARY KEY (`leave_type_id`),
  ADD UNIQUE KEY `code` (`code`);

--
-- Indexuri pentru tabele `leave_workflow`
--
ALTER TABLE `leave_workflow`
  ADD PRIMARY KEY (`workflow_id`),
  ADD KEY `fk_workflow_request` (`leave_request_id`),
  ADD KEY `fk_workflow_employee` (`empl_id`);

--
-- AUTO_INCREMENT pentru tabele eliminate
--

--
-- AUTO_INCREMENT pentru tabele `attachment`
--
ALTER TABLE `attachment`
  MODIFY `attachment_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pentru tabele `department`
--
ALTER TABLE `department`
  MODIFY `dept_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT pentru tabele `employee`
--
ALTER TABLE `employee`
  MODIFY `empl_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pentru tabele `leave_request`
--
ALTER TABLE `leave_request`
  MODIFY `leave_request_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pentru tabele `leave_type`
--
ALTER TABLE `leave_type`
  MODIFY `leave_type_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT pentru tabele `leave_workflow`
--
ALTER TABLE `leave_workflow`
  MODIFY `workflow_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- Constrângeri pentru tabele eliminate
--

--
-- Constrângeri pentru tabele `attachment`
--
ALTER TABLE `attachment`
  ADD CONSTRAINT `fk_attachment_request` FOREIGN KEY (`leave_request_id`) REFERENCES `leave_request` (`leave_request_id`);

--
-- Constrângeri pentru tabele `department`
--
ALTER TABLE `department`
  ADD CONSTRAINT `fk_department_manager` FOREIGN KEY (`manager_id`) REFERENCES `employee` (`empl_id`);

--
-- Constrângeri pentru tabele `employee`
--
ALTER TABLE `employee`
  ADD CONSTRAINT `fk_employee_department` FOREIGN KEY (`dept_id`) REFERENCES `department` (`dept_id`);

--
-- Constrângeri pentru tabele `leave_request`
--
ALTER TABLE `leave_request`
  ADD CONSTRAINT `fk_leave_request_employee` FOREIGN KEY (`empl_id`) REFERENCES `employee` (`empl_id`),
  ADD CONSTRAINT `fk_leave_request_type` FOREIGN KEY (`leave_type_id`) REFERENCES `leave_type` (`leave_type_id`);

--
-- Constrângeri pentru tabele `leave_workflow`
--
ALTER TABLE `leave_workflow`
  ADD CONSTRAINT `fk_workflow_employee` FOREIGN KEY (`empl_id`) REFERENCES `employee` (`empl_id`),
  ADD CONSTRAINT `fk_workflow_request` FOREIGN KEY (`leave_request_id`) REFERENCES `leave_request` (`leave_request_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
