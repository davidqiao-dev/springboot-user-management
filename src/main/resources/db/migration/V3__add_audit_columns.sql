alter table users
add column created_at timestamp not null
default current_timestamp;

alter table users
add column updated_at timestamp not null
default current_timestamp
on update current_timestamp;



