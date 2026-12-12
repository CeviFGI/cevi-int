-- FR-050, FR-051, ADR-012: the Attachments of an event or a voluntary service offer. Only the
-- metadata lives here; the content is the file attachments/<storageKey> next to the database file.
-- An attachment names its owner by type and id without a foreign key (entity model, ATTACHMENT): the
-- owner is one of two tables, and the application removes the attachments together with the owner.
-- The order of an owner's attachments is kept in position; the application numbers it from 1 and
-- renumbers after a removal, so the column carries no unique constraint of its own.
-- created is UTC text of fixed width, as for events (V1.0.7, InstantConverter).
CREATE TABLE attachments (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    ownerType   TEXT    NOT NULL,
    ownerId     INTEGER NOT NULL,
    fileName    TEXT    NOT NULL,
    contentType TEXT    NOT NULL,
    size        BIGINT  NOT NULL,
    storageKey  TEXT    NOT NULL UNIQUE,
    position    INTEGER NOT NULL,
    created     TEXT    NOT NULL
);

CREATE INDEX attachments_owner ON attachments (ownerType, ownerId, position);
