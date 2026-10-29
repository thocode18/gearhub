insert into products(id,slug,name,description,category,brand) values
('10000000-0000-0000-0000-000000000001','keychron-k2','Keychron K2','Bàn phím cơ 75%, kết nối Bluetooth và USB-C. Sản phẩm minh họa cho dự án học tập.','Bàn phím','Keychron'),
('10000000-0000-0000-0000-000000000002','logitech-mx-master','Logitech MX Master','Chuột không dây cho góc làm việc. Giá và thông số minh họa, không phải báo giá thương mại.','Chuột','Logitech'),
('10000000-0000-0000-0000-000000000003','sony-headphones','Sony Studio Wireless','Tai nghe không dây, thiết kế đệm tai mềm. Dữ liệu minh họa.','Tai nghe','Sony'),
('10000000-0000-0000-0000-000000000004','desk-mat','Desk Mat Essential','Lót bàn làm việc 80 × 30 cm. Bề mặt mềm và đế chống trượt.','Phụ kiện','GearHub'),
('10000000-0000-0000-0000-000000000005','usb-hub','USB-C Hub 7-in-1','Bộ chia cổng USB-C tiện dụng cho laptop. Dữ liệu minh họa.','Phụ kiện','GearHub'),
('10000000-0000-0000-0000-000000000006','keyboard-air','Keychron Air','Bàn phím cơ mỏng cho không gian tối giản. Dữ liệu minh họa.','Bàn phím','Keychron');
insert into skus(id,product_id,code,label,price,stock) values
('20000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','K2-BROWN','Xám · Brown switch',1890000,20),
('20000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000001','K2-RED','Xám · Red switch',1890000,15),
('20000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000002','MX-GRAPHITE','Graphite',2490000,10),
('20000000-0000-0000-0000-000000000004','10000000-0000-0000-0000-000000000003','SONY-BLACK','Đen',3290000,8),
('20000000-0000-0000-0000-000000000005','10000000-0000-0000-0000-000000000004','MAT-MOSS','Xanh rêu',390000,40),
('20000000-0000-0000-0000-000000000006','10000000-0000-0000-0000-000000000005','HUB-SILVER','Bạc',890000,25),
('20000000-0000-0000-0000-000000000007','10000000-0000-0000-0000-000000000006','AIR-WHITE','Trắng · Red switch',2190000,12);
insert into outbox(product_id) select id from products;
insert into settings(key,value) values('shipping_fee','30000');
insert into coupons(code,kind,value,minimum,max_uses,expires_at) values('WELCOME10','PERCENT',10,500000,1000,'2030-12-31T00:00:00Z');
