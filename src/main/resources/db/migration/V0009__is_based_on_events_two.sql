drop table work_item_event;
create table work_item_event(
    board_id uuid not null,
    work_item_id int not null,
    event_id int not null,
    primary key (board_id, work_item_id, event_id),
    event_type varchar(20) not null,
    date_committed timestamp not null default current_timestamp,
    data jsonb not null
);
