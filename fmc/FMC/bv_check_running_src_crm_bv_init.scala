%sql
-- Databricks notebook source
/*
 __     __          _ _                           _      __  ___  __   __   
 \ \   / /_ _ _   _| | |_ ___ ____   ___  ___  __| |     \ \/ _ \/ /  /_/   
  \ \ / / _` | | | | | __/ __|  _ \ / _ \/ _ \/ _` |      \/ / \ \/ /\      
   \ V / (_| | |_| | | |_\__ \ |_) |  __/  __/ (_| |      / / \/\ \/ /      
    \_/ \__,_|\__,_|_|\__|___/ .__/ \___|\___|\__,_|     /_/ \/_/\__/       
                             |_|                                            

Vaultspeed version: 5.7.2.9, generation date: 2024/11/27 16:02:15
DV_NAME: crm_dv - Release: crm_dv_R5_Main(5) - Comment: crm_dv_R5_Main - Release date: 2024/11/27 14:03:36
 */


SET spark.sql.ansi.enabled=true;
SELECT 1/(
	SELECT SUM(0)
	FROM `crm.crm_fmc`.`fmc_loading_history`
	WHERE `src_bk` IN ('actvy', 'lf')
	AND `success_flag` is null
);


