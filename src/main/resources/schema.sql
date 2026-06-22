CREATE EXTENSION IF NOT EXISTS vector;

create table if not exists documents (
    id serial primary key,
    file_name text not null,
    src_path text not null
);

create table if not exists document_chunks (
    id serial primary key,
    document_id integer not null references documents(id) on delete cascade,
    chunk_index integer not null,
    chunk_text text not null,
    embedding vector(300) not null
)