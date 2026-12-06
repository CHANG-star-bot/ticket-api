INSERT INTO tickets(title,description)
values ('Network down','Room B');
INSERT INTO tickets(title,description,status)
values ('Printer repaired','Room C','CLOSED');
SELECT * FROM tickets;
SELECT id,title FROM tickets;
SELECT * FROM tickets
WHERE status='OPEN';
SELECT * FROM tickets
WHERE status='CLOSED';
SELECT * FROM tickets
WHERE title LIKE '%Printer%';
SELECT * FROM tickets
WHERE title LIKE '%Printer%'
  AND status='OPEN';
SELECT * FROM tickets
WHERE title LIKE '%Network%'
   OR status='CLOSED';
SELECT * FROM tickets
ORDER BY id desc ;
SELECT id,title FROM tickets
WHERE status='OPEN'
ORDER BY id ASC ;
UPDATE tickets
set status='IN_PROGRESS'
WHERE id=1;
SELECT status FROM tickets
WHERE id=1;
INSERT INTO tickets(title)
values ('Temporary ticket');
SELECT id FROM tickets
WHERE title='Temporary ticket';
DELETE FROM tickets
WHERE id=5;
SELECT * FROM tickets;
INSERT INTO tickets (id, title)
VALUES (1, 'Duplicate test');
INSERT INTO tickets (title)
VALUES ('');

-- 实验 A：重复主键（确保 id=1 已存在）
INSERT INTO tickets (id, title)
VALUES (1, 'Duplicate test');

-- 实验 B：NULL 标题
INSERT INTO tickets (title)
VALUES (NULL);

-- 实验 C：空字符串标题
INSERT INTO tickets (title)
VALUES ('');

-- 实验 D：非法状态
INSERT INTO tickets (title, status)
VALUES ('Invalid status test', 'UNKNOWN');

SELECT * FROM tickets ORDER BY id ASC;

DELETE FROM tickets
WHERE id IN (6, 7, 8);
UPDATE tickets
SET status = 'IN_PROGRESS'
WHERE id = 1;