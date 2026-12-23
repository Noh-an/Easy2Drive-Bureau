CREATE TABLE `Evenement` ( 
  `id` INT AUTO_INCREMENT NOT NULL,
  `loginUser` VARCHAR(50) NOT NULL,
  `ipUser` VARCHAR(16) NOT NULL,
  `typeEvent` VARCHAR(20) NOT NULL,
  `tableCible` VARCHAR(20) NOT NULL,
  `date` DATE NOT NULL,
   PRIMARY KEY (`id`)
);
