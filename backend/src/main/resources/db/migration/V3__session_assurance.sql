alter table sessions add column mfa_verified boolean not null default false;
alter table orders add constraint order_states check(status in ('PLACED','PENDING_PAYMENT','CONFIRMED','SHIPPING','DELIVERED','CANCELLED','EXPIRED'));
alter table orders add constraint order_amounts check(subtotal>=0 and discount>=0 and discount<=subtotal and shipping>=0);
alter table products alter column slug type varchar(150);
create index outbox_ready on outbox(available_at,id);
create index orders_expiration on orders(expires_at) where status='PENDING_PAYMENT';
