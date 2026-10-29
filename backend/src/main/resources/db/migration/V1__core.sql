create table accounts (
 id uuid primary key, email varchar(254) not null unique, name varchar(100) not null,
 password_hash varchar(200), role varchar(20) not null check (role in ('CUSTOMER','STAFF','ADMIN')),
 verified boolean not null default false, enabled boolean not null default true,
 mfa_secret text, mfa_enabled boolean not null default false, mfa_last_step bigint not null default -1,
 created_at timestamptz not null default now()
);
create table sessions (
 id uuid primary key, account_id uuid not null references accounts(id), expires_at timestamptz not null,
 revoked boolean not null default false, created_at timestamptz not null default now()
);
create table refresh_tokens (
 hash varchar(64) primary key, session_id uuid not null references sessions(id), used boolean not null default false,
 expires_at timestamptz not null
);
create table auth_tokens (
 hash varchar(64) primary key, account_id uuid not null references accounts(id), purpose varchar(30) not null,
 expires_at timestamptz not null
);
create table recovery_codes (hash varchar(64) primary key, account_id uuid not null references accounts(id));
create table oauth_accounts (provider varchar(30), subject varchar(255), account_id uuid not null references accounts(id), primary key(provider,subject));
create table products (
 id uuid primary key, slug varchar(120) not null unique, name varchar(200) not null,
 description text not null default '', category varchar(100) not null, brand varchar(100) not null,
 image_url text, active boolean not null default true, version bigint not null default 0,
 created_at timestamptz not null default now()
);
create table skus (
 id uuid primary key, product_id uuid not null references products(id), code varchar(80) not null unique,
 label varchar(150) not null, price bigint not null check(price > 0 and price <= 1000000000),
 stock integer not null check(stock >= 0), reserved integer not null default 0 check(reserved >= 0 and reserved <= stock),
 active boolean not null default true
);
create index skus_product on skus(product_id);
create table cart_items (
 account_id uuid references accounts(id), sku_id uuid references skus(id), quantity integer not null check(quantity between 1 and 99),
 primary key(account_id,sku_id)
);
create table addresses (
 id uuid primary key, account_id uuid not null references accounts(id), recipient varchar(100) not null,
 phone varchar(30) not null, line text not null
);
create table coupons (
 code varchar(40) primary key, kind varchar(10) not null check(kind in ('FIXED','PERCENT')),
 value bigint not null check(value > 0), minimum bigint not null default 0 check(minimum >= 0),
 max_uses integer not null check(max_uses > 0), used integer not null default 0 check(used >= 0 and used <= max_uses),
 expires_at timestamptz not null, active boolean not null default true,
 check(kind <> 'PERCENT' or value <= 100)
);
create table orders (
 id uuid primary key, account_id uuid not null references accounts(id), idempotency_key varchar(100) not null,
 request_hash varchar(64) not null, status varchar(30) not null,
 payment_status varchar(30) not null, payment_method varchar(20) not null,
 subtotal bigint not null, discount bigint not null, shipping bigint not null, total bigint not null,
 address jsonb not null, coupon varchar(40), expires_at timestamptz,
 created_at timestamptz not null default now(), unique(account_id,idempotency_key),
 check(total = subtotal - discount + shipping and total >= 0)
);
create index orders_owner on orders(account_id,created_at desc);
create table order_items (
 order_id uuid references orders(id), sku_id uuid references skus(id), product_name varchar(200) not null,
 sku_label varchar(150) not null, unit_price bigint not null, quantity integer not null check(quantity > 0),
 primary key(order_id,sku_id)
);
create table payments (
 id uuid primary key, order_id uuid not null unique references orders(id), provider varchar(20) not null,
 status varchar(30) not null, amount bigint not null, provider_reference varchar(100) unique,
 created_at timestamptz not null default now()
);
create table notifications (
 id bigserial primary key, account_id uuid not null references accounts(id), message text not null,
 order_id uuid references orders(id), read_at timestamptz, created_at timestamptz not null default now()
);
create index notifications_owner on notifications(account_id,id);
create table outbox (
 id bigserial primary key, product_id uuid not null references products(id), attempts integer not null default 0,
 available_at timestamptz not null default now(), created_at timestamptz not null default now()
);
create table audit_log (
 id bigserial primary key, actor_id uuid references accounts(id), action varchar(100) not null,
 target varchar(200) not null, created_at timestamptz not null default now()
);
create table settings (key varchar(80) primary key, value varchar(500) not null);
