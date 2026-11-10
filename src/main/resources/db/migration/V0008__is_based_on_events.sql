drop table work_item_agg;
create table work_item_event(
    work_item_id uuid not null,
    event_id int not null,
    primary key (work_item_id, event_id),
    event_type varchar(20) not null,
    date_committed timestamp not null default current_timestamp,
    data jsonb not null
);
