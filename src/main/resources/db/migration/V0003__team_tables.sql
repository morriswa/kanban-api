create table team(
   id uuid primary key,
   user_id uuid not null,
   name varchar(255) not null unique,
   date_created timestamp not null default current_timestamp
);

create table team_roster(
    user_id uuid not null,
    team_id uuid not null,
    primary key (user_id, team_id),
    date_created timestamp not null default current_timestamp
);
