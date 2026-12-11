-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Tempo de geração: 10-Dez-2026 às 23:05
-- Versão do servidor: 10.4.32-MariaDB
-- versão do PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Banco de dados: `restaurante`
--

-- --------------------------------------------------------

--
-- Estrutura da tabela `bairros`
--

CREATE TABLE `bairros` (
  `id` int(11) NOT NULL,
  `cep_inicial` varchar(255) DEFAULT NULL,
  `cidade` varchar(255) DEFAULT NULL,
  `estado` varchar(255) DEFAULT NULL,
  `nome` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `bairros`
--

INSERT INTO `bairros` (`id`, `cep_inicial`, `cidade`, `estado`, `nome`, `created_at`, `updated_at`) VALUES
(1, '98280000', 'Panambi', 'RS', 'Centro', '2026-09-22 23:06:34', '2026-09-22 23:06:34'),
(2, '98280000', 'Panambi', 'RS', 'Morro do Grosse', '2026-09-22 23:06:56', '2026-09-22 23:06:56'),
(3, '98280000', 'Panambi', 'RS', 'Fatima', '2026-09-22 23:07:02', '2026-09-22 23:07:02'),
(4, '98280000', 'Panambi', 'RS', 'Medianeira', '2026-09-22 23:07:08', '2026-09-22 23:07:08'),
(5, '98280000', 'Panambi', 'RS', 'Erica', '2026-09-22 23:07:35', '2026-09-22 23:07:35'),
(6, '98280000', 'Panambi', 'RS', 'Piratini', '2026-09-22 23:07:43', '2026-09-22 23:07:43'),
(7, '98280000', 'Panambi', 'RS', 'Italiana', '2026-12-10 01:50:32', '2026-12-10 01:50:32'),
(8, '98280000', 'Panambi', 'RS', 'Moinho Velho', '2026-12-10 20:59:09', '2026-12-10 20:59:09');

-- --------------------------------------------------------

--
-- Estrutura da tabela `contratos`
--

CREATE TABLE `contratos` (
  `id` int(11) NOT NULL,
  `assinatura_cliente` varchar(255) DEFAULT NULL,
  `conteudo` text NOT NULL,
  `data_aprovacao` datetime(6) DEFAULT NULL,
  `data_assinatura` datetime(6) DEFAULT NULL,
  `data_criacao` datetime(6) NOT NULL,
  `status` varchar(30) NOT NULL,
  `administrador_id` int(11) DEFAULT NULL,
  `oferta_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `contratos`
--

INSERT INTO `contratos` (`id`, `assinatura_cliente`, `conteudo`, `data_aprovacao`, `data_assinatura`, `data_criacao`, `status`, `administrador_id`, `oferta_id`) VALUES
(6, 'Paulo Ricardo Costa Beber', 'MINUTA DE CONTRATO DE NEGOCIAÇÃO IMOBILIÁRIA\n\n1. PARTES\nCLIENTE/PROPONENTE: Paulo Ricardo, e-mail paulo.37026@aluno.iffar.edu.br.\nCORRETOR RESPONSÁVEL: Corretor Teste.\n\n2. IMÓVEL\nCasa: Casa com 4 quartos à venda.\nEndereço: Não informado, Medianeira, Panambi, RS, CEP .\nFinalidade cadastrada: VENDA.\n\n3. VALOR E CONDIÇÕES\nValor negociado na oferta aceita #12: R$ 3.900.000,00.\nA forma de pagamento e demais condições comerciais deverão\ncorresponder ao que foi acordado entre as partes e formalizado\nno instrumento definitivo.\n\n4. DECLARAÇÕES\nAs partes declaram que os dados acima identificam a negociação\ne o imóvel objeto desta minuta. A conclusão da operação depende\nda conferência dos documentos, da definição das condições\ncomplementares aplicáveis e da assinatura das partes.\n\n5. ASSINATURAS\nEsta minuta será submetida à aprovação da imobiliária e,\napós aprovada, poderá ser assinada eletronicamente pelo cliente.\nA confirmação eletrônica de assinatura e sua data serão\nregistradas neste documento.\n\nLocal e data da preparação: 10/12/2026 às 22:37.\n', '2026-12-10 22:39:47.000000', '2026-12-10 22:41:29.000000', '2026-12-10 22:37:07.000000', 'ASSINADO', 5, 12);

-- --------------------------------------------------------

--
-- Estrutura da tabela `favoritos`
--

CREATE TABLE `favoritos` (
  `id` int(11) NOT NULL,
  `data_favorito` datetime(6) DEFAULT NULL,
  `cliente_id` int(11) NOT NULL,
  `imovel_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `favoritos`
--

INSERT INTO `favoritos` (`id`, `data_favorito`, `cliente_id`, `imovel_id`) VALUES
(3, '2026-12-10 22:34:57.000000', 6, 9);

-- --------------------------------------------------------

--
-- Estrutura da tabela `fotos_imoveis`
--

CREATE TABLE `fotos_imoveis` (
  `id` int(11) NOT NULL,
  `caminho` varchar(255) DEFAULT NULL,
  `capa` bit(1) DEFAULT NULL,
  `nome_arquivo` varchar(255) DEFAULT NULL,
  `ordem` int(11) DEFAULT NULL,
  `imovel_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `fotos_imoveis`
--

INSERT INTO `fotos_imoveis` (`id`, `caminho`, `capa`, `nome_arquivo`, `ordem`, `imovel_id`) VALUES
(8, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\f025586a-76c3-4486-a622-8eca7774d41c_18afd2e1-3af8-4771-93ed-bbfa27d3af7fjpeg.jpeg', b'0', 'f025586a-76c3-4486-a622-8eca7774d41c_18afd2e1-3af8-4771-93ed-bbfa27d3af7fjpeg.jpeg', NULL, 8),
(9, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\e2b3d5f0-d807-4be0-a752-fb8796378572_65e33dd3-e5d9-4919-a9f6-2b96cda4d327jpeg.jpeg', b'0', 'e2b3d5f0-d807-4be0-a752-fb8796378572_65e33dd3-e5d9-4919-a9f6-2b96cda4d327jpeg.jpeg', NULL, 8),
(10, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\59e59ca5-b29c-477a-a892-d094a82e38da_cfa88ae2-3a60-434a-bd08-60760f82099ejpeg.jpeg', b'0', '59e59ca5-b29c-477a-a892-d094a82e38da_cfa88ae2-3a60-434a-bd08-60760f82099ejpeg.jpeg', NULL, 8),
(11, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\bda48e91-ebae-4c4b-8e9a-df5a19f52891_e072c446-86da-4400-bebc-7570045e062ejpeg.jpeg', b'0', 'bda48e91-ebae-4c4b-8e9a-df5a19f52891_e072c446-86da-4400-bebc-7570045e062ejpeg.jpeg', NULL, 8),
(12, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\2c8e432f-6572-479a-8936-c5d0332c0e0c_fb2f029a-964b-4ac1-a408-9b26007ea76ejpeg.jpeg', b'0', '2c8e432f-6572-479a-8936-c5d0332c0e0c_fb2f029a-964b-4ac1-a408-9b26007ea76ejpeg.jpeg', NULL, 8),
(13, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\6701f6a4-5f75-4daf-983c-d5ab2a765e3b_whatsappimage2025-04-23at103514jpeg.jpeg', b'0', '6701f6a4-5f75-4daf-983c-d5ab2a765e3b_whatsappimage2025-04-23at103514jpeg.jpeg', NULL, 8),
(14, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\a63de972-91c8-434f-8ff2-883623691cfd_18afd2e1-3af8-4771-93ed-bbfa27d3af7fjpeg.jpeg', b'0', 'a63de972-91c8-434f-8ff2-883623691cfd_18afd2e1-3af8-4771-93ed-bbfa27d3af7fjpeg.jpeg', NULL, 8),
(15, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\e4886239-ac9a-455b-9db1-5a5db2747997_65e33dd3-e5d9-4919-a9f6-2b96cda4d327jpeg.jpeg', b'0', 'e4886239-ac9a-455b-9db1-5a5db2747997_65e33dd3-e5d9-4919-a9f6-2b96cda4d327jpeg.jpeg', NULL, 8),
(16, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\f2341c36-b925-4031-884d-4dda3e900ed3_cfa88ae2-3a60-434a-bd08-60760f82099ejpeg.jpeg', b'0', 'f2341c36-b925-4031-884d-4dda3e900ed3_cfa88ae2-3a60-434a-bd08-60760f82099ejpeg.jpeg', NULL, 8),
(17, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\2f6d5019-9f25-4e9e-b92d-e03d9858d470_e072c446-86da-4400-bebc-7570045e062ejpeg.jpeg', b'0', '2f6d5019-9f25-4e9e-b92d-e03d9858d470_e072c446-86da-4400-bebc-7570045e062ejpeg.jpeg', NULL, 8),
(18, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\13bcd9a0-10ae-49e0-831e-9dd2cb511c86_fb2f029a-964b-4ac1-a408-9b26007ea76ejpeg.jpeg', b'0', '13bcd9a0-10ae-49e0-831e-9dd2cb511c86_fb2f029a-964b-4ac1-a408-9b26007ea76ejpeg.jpeg', NULL, 8),
(19, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\8\\f8c69b2e-d980-414d-b9f1-33adb7a5f2a8_whatsappimage2025-04-23at103514jpeg.jpeg', b'1', 'f8c69b2e-d980-414d-b9f1-33adb7a5f2a8_whatsappimage2025-04-23at103514jpeg.jpeg', NULL, 8),
(20, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\9\\edd3ced9-3a0f-41b5-9cef-4b6790a8cd97_3fa210a2-6bd2-4478-8436-c0cb862f10f0jpeg.jpeg', b'0', 'edd3ced9-3a0f-41b5-9cef-4b6790a8cd97_3fa210a2-6bd2-4478-8436-c0cb862f10f0jpeg.jpeg', NULL, 9),
(21, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\9\\f18aa64f-57b9-4cca-858a-c9e850bd2b4d_47fa337a-ecac-4a26-b90e-6afc75c79a4djpeg.jpeg', b'0', 'f18aa64f-57b9-4cca-858a-c9e850bd2b4d_47fa337a-ecac-4a26-b90e-6afc75c79a4djpeg.jpeg', NULL, 9),
(22, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\9\\157fc13e-2d95-4445-9470-60707108173a_73cd0e18-1554-4333-8ba4-8addb3b2dec6jpeg.jpeg', b'0', '157fc13e-2d95-4445-9470-60707108173a_73cd0e18-1554-4333-8ba4-8addb3b2dec6jpeg.jpeg', NULL, 9),
(23, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\9\\657c51fd-62cd-4aa4-91ea-36995d0103b0_c5c8275b-3cfb-4cf0-929f-03c4dc2d1140jpeg.jpeg', b'1', '657c51fd-62cd-4aa4-91ea-36995d0103b0_c5c8275b-3cfb-4cf0-929f-03c4dc2d1140jpeg.jpeg', NULL, 9),
(24, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\9\\a303ed4e-1356-431a-a436-a52b930c30ef_dae82148-bf3c-4e3c-b7c7-836af920e3e4jpeg.jpeg', b'0', 'a303ed4e-1356-431a-a436-a52b930c30ef_dae82148-bf3c-4e3c-b7c7-836af920e3e4jpeg.jpeg', NULL, 9),
(25, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\10\\foto1.webp', b'1', 'foto1.webp', 1, 10),
(26, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\10\\foto3.webp', b'0', 'foto3.webp', 2, 10),
(27, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\10\\foto4.webp', b'0', 'foto4.webp', 3, 10),
(28, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\10\\foto5.webp', b'0', 'foto5.webp', 4, 10),
(29, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\11\\1200d167-d9f3-4d61-9e50-2e62cd68e95a_whatsappimage2024-07-31at173939jpeg.jpeg', b'0', '1200d167-d9f3-4d61-9e50-2e62cd68e95a_whatsappimage2024-07-31at173939jpeg.jpeg', NULL, 11),
(30, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\11\\22104b42-56c6-4a7b-886e-088db8e29d5d_whatsappimage2024-07-31at173940jpeg.jpeg', b'0', '22104b42-56c6-4a7b-886e-088db8e29d5d_whatsappimage2024-07-31at173940jpeg.jpeg', NULL, 11),
(31, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\11\\1269af49-a548-45e1-a90a-340d83fe902d_whatsappimage2024-07-31at1739451jpeg.jpeg', b'1', '1269af49-a548-45e1-a90a-340d83fe902d_whatsappimage2024-07-31at1739451jpeg.jpeg', NULL, 11),
(32, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\12\\fc60e156-96d2-4edd-a0de-e0bff350c069_whatsappimage2025-11-28at163057jpeg.jpeg', b'0', 'fc60e156-96d2-4edd-a0de-e0bff350c069_whatsappimage2025-11-28at163057jpeg.jpeg', NULL, 12),
(33, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\12\\fd662829-7d02-49ae-a237-f5f2088aad0c_whatsappimage2025-11-28at163058jpeg.jpeg', b'1', 'fd662829-7d02-49ae-a237-f5f2088aad0c_whatsappimage2025-11-28at163058jpeg.jpeg', NULL, 12),
(34, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\12\\c316e9f4-6609-4079-9a6f-d985008160ea_whatsappimage2025-11-28at1630581jpeg.jpeg', b'0', 'c316e9f4-6609-4079-9a6f-d985008160ea_whatsappimage2025-11-28at1630581jpeg.jpeg', NULL, 12),
(35, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\12\\23dc3990-c044-4776-b94f-dc85f93e9081_whatsappimage2025-11-28at1630582jpeg.jpeg', b'0', '23dc3990-c044-4776-b94f-dc85f93e9081_whatsappimage2025-11-28at1630582jpeg.jpeg', NULL, 12),
(36, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\13\\24d51c7d-2b72-4cea-bd1b-0f73711aab6d_whatsappimage2025-03-06at143019jpeg.jpeg', b'0', '24d51c7d-2b72-4cea-bd1b-0f73711aab6d_whatsappimage2025-03-06at143019jpeg.jpeg', NULL, 13),
(37, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\13\\69f690d7-18fc-4457-81a6-2bf1cd9bbc05_whatsappimage2025-03-06at143022jpeg.jpeg', b'1', '69f690d7-18fc-4457-81a6-2bf1cd9bbc05_whatsappimage2025-03-06at143022jpeg.jpeg', NULL, 13),
(38, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\13\\b793e625-b965-43b1-a6a4-9d7f1f6be050_whatsappimage2025-03-06at1430191jpeg.jpeg', b'0', 'b793e625-b965-43b1-a6a4-9d7f1f6be050_whatsappimage2025-03-06at1430191jpeg.jpeg', NULL, 13),
(39, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\demo\\uploads\\14\\3d3b6c0a-40c0-4c41-8c0c-3f1944a804d0_whatsappimage2026-12-09at1538131jpeg.jpeg', b'1', '3d3b6c0a-40c0-4c41-8c0c-3f1944a804d0_whatsappimage2026-12-09at1538131jpeg.jpeg', NULL, 14),
(40, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\uploads\\15\\52600768-4fac-4a07-9485-b355bc24614c_whatsappimage2024-11-04at140143jpeg.jpeg', b'0', '52600768-4fac-4a07-9485-b355bc24614c_whatsappimage2024-11-04at140143jpeg.jpeg', NULL, 15),
(41, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\uploads\\15\\d298104f-1a84-4f3d-a416-711117a2d231_whatsappimage2024-11-04at1401451jpeg.jpeg', b'0', 'd298104f-1a84-4f3d-a416-711117a2d231_whatsappimage2024-11-04at1401451jpeg.jpeg', NULL, 15),
(42, 'C:\\Users\\Paulo\\Desktop\\Sistemas Para Internet\\Sexto Semestre\\PROGRAMAÇÃO WEB IV\\Trabalho Final\\Projeto\\uploads\\15\\2ced6964-2d16-4639-a12d-1854e968674f_whatsappimage2026-12-02at090538jpeg.jpeg', b'1', '2ced6964-2d16-4639-a12d-1854e968674f_whatsappimage2026-12-02at090538jpeg.jpeg', NULL, 15);

-- --------------------------------------------------------

--
-- Estrutura da tabela `imoveis`
--

CREATE TABLE `imoveis` (
  `id` int(11) NOT NULL,
  `area_construida` decimal(15,2) DEFAULT NULL,
  `area_total` decimal(15,2) DEFAULT NULL,
  `banheiros` int(11) DEFAULT NULL,
  `caracteristicas` text DEFAULT NULL,
  `cep` varchar(255) DEFAULT NULL,
  `complemento` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `descricao` text DEFAULT NULL,
  `destaque` bit(1) DEFAULT NULL,
  `dormitorios` int(11) DEFAULT NULL,
  `endereco` varchar(255) DEFAULT NULL,
  `finalidade` varchar(255) DEFAULT NULL,
  `garagem` int(11) DEFAULT NULL,
  `numero` varchar(255) DEFAULT NULL,
  `preco_aluguel` decimal(15,2) DEFAULT NULL,
  `preco_venda` decimal(15,2) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `titulo` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `usuario_id` int(11) DEFAULT NULL,
  `bairro_id` int(11) DEFAULT NULL,
  `tipo_imovel_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `imoveis`
--

INSERT INTO `imoveis` (`id`, `area_construida`, `area_total`, `banheiros`, `caracteristicas`, `cep`, `complemento`, `created_at`, `descricao`, `destaque`, `dormitorios`, `endereco`, `finalidade`, `garagem`, `numero`, `preco_aluguel`, `preco_venda`, `status`, `titulo`, `updated_at`, `usuario_id`, `bairro_id`, `tipo_imovel_id`) VALUES
(8, 371.00, 825.00, 1, 'Lareira, Piscina, Piscina aquecida, Cozinha, Área de serviço, Ar-condicionado, Escritório, Quintal', '98280000', '', NULL, '', b'1', 3, '', 'VENDA', 2, '', NULL, 4000000.00, 'DISPONIVEL', 'Casa com 3 quartos à venda', '2026-12-09 23:30:08.000000', NULL, 7, 1),
(9, 354.00, 750.00, 5, 'Adega, Cozinha, Área de serviço, Espaço gourmet, Escritório, Closet, Ar-condicionado, Placas solares, Aquecimento solar', '', '', NULL, '', b'0', 4, '', 'VENDA', 2, '', NULL, 3950000.00, 'VENDIDO', 'Casa com 4 quartos à venda', NULL, NULL, 4, 1),
(10, 208.00, 208.00, 2, 'Ar-condicionado, Area de serviço, Armário embutido, Churrasqueira, Cozinha, Entrada lateral, Geladeira, Jardim, Lareira, Lavabo, Microondas, Móveis planejados, Suíte', '98280000', '', '2026-12-10 17:49:01.000000', 'Casa à venda e para alugar com 3 quartos e 208m² no bairro Nossa Senhora de Fátima. Anúncio original: https://www.imobiliariapanambi.com.br/imovel/casa-com-3-quartos-a-venda-e-para-alugar-e-2-vagas-bairro-nossa-senhora-de-fatima-em-panambi/1675', b'1', 3, 'Rua Holanda', 'VENDA_ALUGUEL', 2, '193', NULL, 1200000.00, 'DISPONIVEL', 'Casa com 3 quartos à venda e para alugar', '2026-12-10 17:49:01.000000', NULL, 3, 1),
(11, 103.00, NULL, 1, 'Cozinha, Área de serviço, Ar-condicionado, Churrasqueira, Cozinha planejada, Elevador, Interfone, Salão de festas, Sacada', '', '', NULL, '', b'0', 3, '', 'VENDA', 2, '', NULL, 775000.00, 'DISPONIVEL', 'Apartamento com 3 quartos à venda', NULL, NULL, 3, 2),
(12, 264.00, 312.00, 4, 'Cozinha, Closet, Lareira, Sala de estar, Sala de jantar, Ar-condicionado, Placas solares', '', '', NULL, '', b'0', 4, '', 'VENDA', 2, '', NULL, 880000.00, 'DISPONIVEL', 'Casa com 3 quartos à venda', NULL, NULL, 8, 1),
(13, 89.00, 400.00, 1, 'Cozinha, Sala de estar, Ar-condicionado', '', '', NULL, '', b'0', 2, '', 'VENDA', 1, '', NULL, 365000.00, 'DISPONIVEL', 'Casa com 2 quartos à venda', NULL, NULL, 6, 1),
(14, 148.00, NULL, 1, '', '', '', NULL, '', b'0', 3, '', 'ALUGUEL', 1, '', 2000.00, NULL, 'DISPONIVEL', 'Casa com 3 quartos para alugar', NULL, NULL, 6, 1),
(15, 120.00, NULL, 2, 'Sacada, Jardim', '', '', NULL, '', b'0', 3, '', 'VENDA_ALUGUEL', 2, '', 2500.00, 750000.00, 'DISPONIVEL', 'Apartamento 2 quartos centro', NULL, NULL, 1, 2);

-- --------------------------------------------------------

--
-- Estrutura da tabela `ofertas`
--

CREATE TABLE `ofertas` (
  `id` int(11) NOT NULL,
  `data_oferta` datetime(6) NOT NULL,
  `observacao` text DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `valor_oferta` decimal(15,2) NOT NULL,
  `cliente_id` int(11) NOT NULL,
  `corretor_id` int(11) DEFAULT NULL,
  `imovel_id` int(11) NOT NULL,
  `tipo_oferta` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `ofertas`
--

INSERT INTO `ofertas` (`id`, `data_oferta`, `observacao`, `status`, `valor_oferta`, `cliente_id`, `corretor_id`, `imovel_id`, `tipo_oferta`) VALUES
(12, '2026-12-10 22:36:02.000000', 'compra avista', 'ACEITA', 3900000.00, 6, 7, 9, 'VENDA');

-- --------------------------------------------------------

--
-- Estrutura da tabela `tipos_imoveis`
--

CREATE TABLE `tipos_imoveis` (
  `id` int(11) NOT NULL,
  `nome` varchar(255) NOT NULL,
  `descricao` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `tipos_imoveis`
--

INSERT INTO `tipos_imoveis` (`id`, `nome`, `descricao`, `created_at`, `updated_at`) VALUES
(1, 'Casa', 'Imóvel residencial destinado à moradia, geralmente constituído por quartos, sala, cozinha e banheiro.', '2026-09-22 23:21:37', '2026-09-22 23:21:37'),
(2, 'Apartamento', 'Unidade residencial localizada em um edifício.', '2026-09-22 23:22:23', '2026-09-22 23:22:23'),
(3, 'Terreno', 'Área de terra destinada à construção de um imóvel.', '2026-09-22 23:22:35', '2026-09-22 23:22:35');

-- --------------------------------------------------------

--
-- Estrutura da tabela `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `nome` varchar(255) DEFAULT NULL,
  `senha` varchar(255) DEFAULT NULL,
  `tipo` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Extraindo dados da tabela `usuarios`
--

INSERT INTO `usuarios` (`id`, `email`, `nome`, `senha`, `tipo`) VALUES
(1, 'paulo@email.com', 'Paulo', '$2a$10$5Xo0HLM3A4.j42aafq8xqOdnTPm1Sr5Yh1uhqxXKl1cPLqb4iBugC', 'USER'),
(4, 'paulo@example.com', 'Paulo Ricardo', '$2a$10$lvnvKbCZYTorERpw2NKXteYfqm.tETgI9r4T1xjoe1ZmBRnbs1gHi', 'ADMIN'),
(5, 'tiago@tiago.com', 'tiago', '$2a$10$VjWVKd5neahRckXblh/bqeqMgedqt4ON3ADooagAjHHEykEDqgJdW', 'ADMIN'),
(6, 'paulo.37026@aluno.iffar.edu.br', 'Paulo Ricardo', '$2a$10$6aajhI0wcxGVTm9Plk/ieeLLE/5o7teEGeYgu.9Xsih7YFLyOfWLK', 'USER'),
(7, 'corretor@corretor.com', 'Corretor Teste', '$2a$10$6irgzOoWTIWAyyPJkHSEKeVvJthnsMriHUkLGlAlilgI22pEV6Whu', 'CORRETOR');

--
-- Índices para tabelas despejadas
--

--
-- Índices para tabela `bairros`
--
ALTER TABLE `bairros`
  ADD PRIMARY KEY (`id`);

--
-- Índices para tabela `contratos`
--
ALTER TABLE `contratos`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK90snmgaot1ywcdr0j67i601e9` (`oferta_id`),
  ADD KEY `FK3sp80c0pv06qnt7a5bhiafp13` (`administrador_id`);

--
-- Índices para tabela `favoritos`
--
ALTER TABLE `favoritos`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKglh16quvqb2y419kwxmhhaxt3` (`cliente_id`,`imovel_id`),
  ADD KEY `FK8mmgjkewbwb9gxu7xm5a1nli` (`imovel_id`);

--
-- Índices para tabela `fotos_imoveis`
--
ALTER TABLE `fotos_imoveis`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKlxjlrrwj621jii9i201qr6x3d` (`imovel_id`);

--
-- Índices para tabela `imoveis`
--
ALTER TABLE `imoveis`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKlbe75ud15gr1jhci27a5febtj` (`bairro_id`),
  ADD KEY `FK8l4n1619tyasatoa0a7051ins` (`tipo_imovel_id`);

--
-- Índices para tabela `ofertas`
--
ALTER TABLE `ofertas`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKjjxe4svjyda1j11ts9yvjoi1m` (`cliente_id`),
  ADD KEY `FKcmypvfffjhqr40m5esyog069o` (`corretor_id`),
  ADD KEY `FK45qxoglntnt4fgdu3b8gdohj5` (`imovel_id`);

--
-- Índices para tabela `tipos_imoveis`
--
ALTER TABLE `tipos_imoveis`
  ADD PRIMARY KEY (`id`);

--
-- Índices para tabela `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT de tabelas despejadas
--

--
-- AUTO_INCREMENT de tabela `bairros`
--
ALTER TABLE `bairros`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT de tabela `contratos`
--
ALTER TABLE `contratos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT de tabela `favoritos`
--
ALTER TABLE `favoritos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de tabela `fotos_imoveis`
--
ALTER TABLE `fotos_imoveis`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=43;

--
-- AUTO_INCREMENT de tabela `imoveis`
--
ALTER TABLE `imoveis`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT de tabela `ofertas`
--
ALTER TABLE `ofertas`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT de tabela `tipos_imoveis`
--
ALTER TABLE `tipos_imoveis`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de tabela `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- Restrições para despejos de tabelas
--

--
-- Limitadores para a tabela `contratos`
--
ALTER TABLE `contratos`
  ADD CONSTRAINT `FK3sp80c0pv06qnt7a5bhiafp13` FOREIGN KEY (`administrador_id`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `FKiaeme61hk3iji24m00oy8nwwk` FOREIGN KEY (`oferta_id`) REFERENCES `ofertas` (`id`);

--
-- Limitadores para a tabela `favoritos`
--
ALTER TABLE `favoritos`
  ADD CONSTRAINT `FK8mmgjkewbwb9gxu7xm5a1nli` FOREIGN KEY (`imovel_id`) REFERENCES `imoveis` (`id`),
  ADD CONSTRAINT `FKsnw7k3gqhkempxgbo3tar06wk` FOREIGN KEY (`cliente_id`) REFERENCES `usuarios` (`id`);

--
-- Limitadores para a tabela `fotos_imoveis`
--
ALTER TABLE `fotos_imoveis`
  ADD CONSTRAINT `FKlxjlrrwj621jii9i201qr6x3d` FOREIGN KEY (`imovel_id`) REFERENCES `imoveis` (`id`);

--
-- Limitadores para a tabela `imoveis`
--
ALTER TABLE `imoveis`
  ADD CONSTRAINT `FK8l4n1619tyasatoa0a7051ins` FOREIGN KEY (`tipo_imovel_id`) REFERENCES `tipos_imoveis` (`id`),
  ADD CONSTRAINT `FKlbe75ud15gr1jhci27a5febtj` FOREIGN KEY (`bairro_id`) REFERENCES `bairros` (`id`);

--
-- Limitadores para a tabela `ofertas`
--
ALTER TABLE `ofertas`
  ADD CONSTRAINT `FK45qxoglntnt4fgdu3b8gdohj5` FOREIGN KEY (`imovel_id`) REFERENCES `imoveis` (`id`),
  ADD CONSTRAINT `FKcmypvfffjhqr40m5esyog069o` FOREIGN KEY (`corretor_id`) REFERENCES `usuarios` (`id`),
  ADD CONSTRAINT `FKjjxe4svjyda1j11ts9yvjoi1m` FOREIGN KEY (`cliente_id`) REFERENCES `usuarios` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
