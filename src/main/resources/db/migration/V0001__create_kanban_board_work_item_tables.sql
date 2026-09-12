create table kanban_board(
    id uuid primary key,
    user_id uuid not null,
    name varchar(256) not null,
    date_created timestamp default current_timestamp
);

create table work_item(
    id uuid primary key,
    board_id uuid not null,
    work_item_id bigint not null,
    title varchar(512) not null,
    description text
);
