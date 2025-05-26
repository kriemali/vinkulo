CREATE TABLE IF NOT EXISTS "Usuario" (
	"id" serial NOT NULL UNIQUE,
	"username" varchar(255) NOT NULL UNIQUE,
	"password" bytea NOT NULL,
	"fullname" varchar(100) NOT NULL,
	"email" varchar(255) NOT NULL,
	"FriendList" bigint[],
	"PendingList" bigint[],
	"SentList" bigint[],
	"admin" boolean NOT NULL DEFAULT false,
	"foto_perfil" bigint,
	PRIMARY KEY ("id")
);

CREATE TABLE IF NOT EXISTS "Publicacion" (
	"id" serial NOT NULL UNIQUE,
	"autor" bigint NOT NULL,
	"content" varchar(1000) NOT NULL,
	"images" bigint[] NOT NULL,
	"comments" bigint[],
	"f_creacion" timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
	"f_editado" timestamp with time zone,
	"editado" boolean NOT NULL DEFAULT false,
	"likes" bigint NOT NULL DEFAULT '0',
	PRIMARY KEY ("id")
);

CREATE TABLE IF NOT EXISTS "Comentario" (
	"id" serial NOT NULL UNIQUE,
	"autor" bigint NOT NULL,
	"publicacion" bigint NOT NULL,
	"content" varchar(500) NOT NULL,
	"f_creacion" timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
	"editado" boolean NOT NULL DEFAULT false,
	"likes" bigint NOT NULL DEFAULT '0',
	PRIMARY KEY ("id")
);

CREATE TABLE IF NOT EXISTS "Mensaje" (
	"id" serial NOT NULL UNIQUE,
	"Emisor" bigint NOT NULL,
	"Receptor" bigint NOT NULL,
	"content" varchar(1000) NOT NULL,
	"f_enviado" timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
	"visto" boolean NOT NULL,
	PRIMARY KEY ("id")
);

CREATE TABLE IF NOT EXISTS "Imagen" (
	"id" serial NOT NULL UNIQUE,
	"contenido" bytea NOT NULL,
	PRIMARY KEY ("id")
);

ALTER TABLE "Usuario" ADD CONSTRAINT "Usuario_fk9" FOREIGN KEY ("foto_perfil") REFERENCES "Imagen"("id");
ALTER TABLE "Publicacion" ADD CONSTRAINT "Publicacion_fk1" FOREIGN KEY ("autor") REFERENCES "Usuario"("id");
ALTER TABLE "Comentario" ADD CONSTRAINT "Comentario_fk1" FOREIGN KEY ("autor") REFERENCES "Usuario"("id");

ALTER TABLE "Comentario" ADD CONSTRAINT "Comentario_fk2" FOREIGN KEY ("publicacion") REFERENCES "Publicacion"("id");
ALTER TABLE "Mensaje" ADD CONSTRAINT "Mensaje_fk1" FOREIGN KEY ("Emisor") REFERENCES "Usuario"("id");

ALTER TABLE "Mensaje" ADD CONSTRAINT "Mensaje_fk2" FOREIGN KEY ("Receptor") REFERENCES "Usuario"("id");
