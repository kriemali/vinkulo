CREATE TABLE IF NOT EXISTS USUARIO (
	id serial UNIQUE,
	username varchar(255) NOT NULL UNIQUE,
	password varchar(255) NOT NULL,
	fullname varchar(100) NOT NULL,
	email varchar(255) NOT NULL,
	FriendList bigint[] DEFAULT '{}',
	admin boolean DEFAULT false,
	foto_perfil bigint,
	PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS PUBLICACION (
	id serial UNIQUE,
	autor bigint NOT NULL,
	content varchar(1000) NOT NULL,
	imagen bigint NOT NULL,
	comments bigint[] DEFAULT '{}',
	f_creacion timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
	likes bigint[] DEFAULT '{}',
	PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS COMENTARIO (
	id serial UNIQUE,
	autor bigint NOT NULL,
	publicacion bigint NOT NULL,
	content varchar(500) NOT NULL,
	respuestas bigint[] DEFAULT '{}',
	f_creacion timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
	likes bigint[] DEFAULT '{}',
 	PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS RESPUESTA (
	id serial UNIQUE,
	autor bigint NOT NULL,
	comentario bigint NOT NULL,
	content varchar(500) NOT NULL,
	f_creacion timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS MENSAJE (
	id serial UNIQUE,
	Emisor bigint NOT NULL,
	Receptor bigint NOT NULL,
	content varchar(1000) NOT NULL,
	f_enviado timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS IMAGEN (
	id serial UNIQUE,
	contenido bytea NOT NULL,
	PRIMARY KEY (id)
);

ALTER TABLE USUARIO ADD CONSTRAINT Usuario_fk9 FOREIGN KEY (foto_perfil) REFERENCES IMAGEN(id);

ALTER TABLE PUBLICACION ADD CONSTRAINT Publicacion_fk1 FOREIGN KEY (autor) REFERENCES USUARIO(id);
ALTER TABLE PUBLICACION ADD CONSTRAINT Publicacion_fk2 FOREIGN KEY (imagen) REFERENCES IMAGEN(id);

ALTER TABLE COMENTARIO ADD CONSTRAINT Comentario_fk1 FOREIGN KEY (autor) REFERENCES USUARIO(id);
ALTER TABLE COMENTARIO ADD CONSTRAINT Comentario_fk2 FOREIGN KEY (publicacion) REFERENCES PUBLICACION(id);

ALTER TABLE MENSAJE ADD CONSTRAINT Mensaje_fk1 FOREIGN KEY (Emisor) REFERENCES USUARIO(id);
ALTER TABLE MENSAJE ADD CONSTRAINT Mensaje_fk2 FOREIGN KEY (Receptor) REFERENCES USUARIO(id);

ALTER TABLE RESPUESTA ADD CONSTRAINT Respuesta_fk1 FOREIGN KEY (autor) REFERENCES USUARIO(id);
ALTER TABLE RESPUESTA ADD CONSTRAINT Respuesta_fk2 FOREIGN KEY (comentario) REFERENCES COMENTARIO(id);