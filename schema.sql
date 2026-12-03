-- Esegui tutto questo script in HeidiSQL (scheda Query, F9).
-- ATTENZIONE: cancella e ricrea le tabelle del database magazzinofrocio.

CREATE DATABASE IF NOT EXISTS magazzinofrocio;
USE magazzinofrocio;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS acquisto, magazzino, acquirente, pezzo, cittadino;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE pezzo (
    id_pezzo INT NOT NULL AUTO_INCREMENT,
    codice INT NOT NULL UNIQUE,
    nome VARCHAR(50) NOT NULL,
    marca VARCHAR(50),
    modello VARCHAR(50),
    prezzo_magazzino DECIMAL(10,2) NOT NULL CHECK (prezzo_magazzino >= 0),
    prezzo_acquirente DECIMAL(10,2) NOT NULL CHECK (prezzo_acquirente >= 0),
    PRIMARY KEY (id_pezzo)
);

CREATE TABLE cittadino (
    id_cittadino INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(50) NOT NULL,
    cognome VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_cittadino)
);

CREATE TABLE acquirente (
    id_acquirente INT NOT NULL AUTO_INCREMENT,
    id_cittadino INT NOT NULL,
    sconto INT NOT NULL CHECK (sconto > 0 AND sconto < 100),
    PRIMARY KEY (id_acquirente),
    FOREIGN KEY (id_cittadino) REFERENCES cittadino (id_cittadino)
);

CREATE TABLE magazzino (
    id_magazzino INT NOT NULL AUTO_INCREMENT,
    id_pezzo INT NOT NULL UNIQUE,
    n_pezzi INT NOT NULL CHECK (n_pezzi >= 0),
    guadagno DECIMAL(10,2) NOT NULL DEFAULT 0,
    spesa DECIMAL(10,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (id_magazzino),
    FOREIGN KEY (id_pezzo) REFERENCES pezzo (id_pezzo)
);

CREATE TABLE acquisto (
    id_acquisto INT NOT NULL AUTO_INCREMENT,
    id_acquirente INT NOT NULL,
    id_pezzo INT NOT NULL,
    pezzi_comprati INT NOT NULL CHECK (pezzi_comprati > 0),
    PRIMARY KEY (id_acquisto),
    FOREIGN KEY (id_acquirente) REFERENCES acquirente (id_acquirente),
    FOREIGN KEY (id_pezzo) REFERENCES pezzo (id_pezzo)
);

-- dati di prova
INSERT INTO pezzo (codice, nome, marca, modello, prezzo_magazzino, prezzo_acquirente) VALUES
    (1001, 'Filtro olio', 'Yamaha', 'MT-07', 20, 40),
    (1002, 'Pastiglie freno', 'Honda', 'CB500', 30, 60);

INSERT INTO magazzino (id_pezzo, n_pezzi) SELECT id_pezzo, 20 FROM pezzo;
