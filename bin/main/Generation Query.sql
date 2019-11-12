SELECT
	dpa.designID,
    dpa.ProductColorID,
    dsn.DesignLabel,
    dsn.LineupID,
    dsn.IsFloating,
    lnp.LineupLabel,
    lnpbrn.BrandID,
    brn.Label AS BrandLabel,
    brn.BrandFPID,
    brn.HasPackaging,
    brn.HasMaxSizePackaging,
    brn.IsCustom,
    brn.PriceCategoryID,
    
    
FROM headcase.tblDesignProductAvailability AS dpa
LEFT JOIN headcase.tblDesigns AS dsn USING(DesignID)
LEFT JOIN headcase.tblLineups AS lnp USING(LineupID)
LEFT JOIN cfxb2b_db.lineups_brand AS lnpbrn USING(LineupID)
LEFT JOIN cfxb2b_db.brands AS brn USING(BrandID)

WHERE
	
    dsn.DesignStatus = 1
    AND lnp.LineupStatus = 1

    AND (
    	(
    		brn.BrandID NOT IN (2, 7, 10, 14, 16) 
    		AND dpa.IsApproved = 1
    	)
    	OR (
    		brn.BrandID IN (2, 7, 10, 14, 16) 
    		AND dpa.IsApproved IN (1, 0)
    	)
    )