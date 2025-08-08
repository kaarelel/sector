UPDATE sector SET parent_id = 1 WHERE id IN (19,18,6,13,12,11,9,5,7,8,3,2,22,21,29,33,25,35,28);
-- Food & Beverage children
UPDATE sector SET parent_id = 6 WHERE id IN (342,43,42,40,39,437,378);
-- Furniture children
UPDATE sector SET parent_id = 13 WHERE id IN (389,385,390,98,101,392,394,341,99);
-- Maritime children
UPDATE sector SET parent_id = 97 WHERE id IN (271,269,230);
-- Metalworking children
UPDATE sector SET parent_id = 11 WHERE id IN (67,263,267,542,75,62,69,66);
-- Plastic & Rubber children
UPDATE sector SET parent_id = 9 WHERE id IN (54,556,559,55,57,53,560);
-- Printing children
UPDATE sector SET parent_id = 5 WHERE id IN (148,150,145);
-- IT & Telecom children
UPDATE sector SET parent_id = 28 WHERE id IN (581,576,121,122);
-- Transport children
UPDATE sector SET parent_id = 21 WHERE id IN (111,114,112,113);