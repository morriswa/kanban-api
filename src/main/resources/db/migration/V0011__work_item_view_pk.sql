drop table work_item_view;
create table work_item_view(
    board_id uuid not null,
    work_item_id int not null,
    primary key (board_id, work_item_id),
    status varchar(32) not null,
    title text,
    description text,
    assigned_to uuid not null,
    date_created timestamp not null default current_timestamp,
    created_by uuid not null,
    last_updated timestamp not null default current_timestamp
);
