-- 文章封面替换：id 2~13（原来 13 篇共用一张 angle.png 默认图）
-- 图片为本地生成的 12 张主题配图，存放在项目根的 files/ 目录，
-- 通过 FileController 的 /files/download/{fileName} 对外提供（该路径在拦截器里免鉴权）。
-- 走的还是原来的 file.base-url 前缀，换域名时不用改这里。
-- 回滚：mysql -uroot -p123456 --default-character-set=utf8mb4 xm-pro < sql/backup_article_20261206_2215.sql

update `article` set `img` = 'http://localhost:9090/files/download/cover2_quality_audit.jpg'      where id = 2;
update `article` set `img` = 'http://localhost:9090/files/download/cover3_robot_line.jpg'         where id = 3;
update `article` set `img` = 'http://localhost:9090/files/download/cover4_webpack_to_vite.jpg'    where id = 4;
update `article` set `img` = 'http://localhost:9090/files/download/cover5_business_travel.jpg'    where id = 5;
update `article` set `img` = 'http://localhost:9090/files/download/cover6_war_room.jpg'           where id = 6;
update `article` set `img` = 'http://localhost:9090/files/download/cover7_account_security.jpg'   where id = 7;
update `article` set `img` = 'http://localhost:9090/files/download/cover8_procurement_warehouse.jpg' where id = 8;
update `article` set `img` = 'http://localhost:9090/files/download/cover9_onboarding.jpg'         where id = 9;
update `article` set `img` = 'http://localhost:9090/files/download/cover10_battery_recycle.jpg'   where id = 10;
update `article` set `img` = 'http://localhost:9090/files/download/cover11_safety_check.jpg'      where id = 11;
update `article` set `img` = 'http://localhost:9090/files/download/cover12_server_room.jpg'       where id = 12;
update `article` set `img` = 'http://localhost:9090/files/download/cover13_hiking.jpg'            where id = 13;
