drop table team_roster;
create table team_member_view(
    team_id uuid not null,
    user_id uuid not null,
    primary key (team_id, user_id),
    invite_id uuid not null,
    date_invited timestamp not null default current_timestamp,
    invited_by uuid not null,
    role varchar(255) not null,
    status varchar(255) not null,
    date_joined timestamp
);
