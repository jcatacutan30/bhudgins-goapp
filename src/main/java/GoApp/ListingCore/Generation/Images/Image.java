package GoApp.ListingCore.Generation.Images;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import GoApp.Configuration;
import GoApp.ListingCore.Entities.Brand;
import GoApp.ListingCore.Entities.Case;
import GoApp.ListingCore.Entities.Design;
import GoApp.ListingCore.Entities.Device;
import GoApp.ListingCore.Entities.Lineup;

public class Image {
	
	private static final String imageBaseUrl = "/";
	private static final String staticImageBaseUrl = "/staticimages/features/";

	public static HashMap<Integer, String> get(Brand brand, Lineup lineup) throws Exception {
		
		HashMap<Integer, String> imageUrls = new HashMap<>();
		
		Case defaultCase = Case.collection.getByCodes(
				Configuration.getString("images.default_case_type"),
				Configuration.getString("images.default_case_color"));
		
		Device defaultDevice = Device.collection.getByCode(
				Configuration.getString("images.default_device"));
		
		imageUrls.put(1, imageBaseUrl + Paths.get(lineup.getCode(),
				Paths.get(defaultCase.getTypeCode(), defaultCase.getColorCode(),
				defaultDevice.getCode(), "2.jpg").toString().replace(File.separator, "-"))
				.toString().replace(File.separator, "/"));
		
		imageUrls.put(2, imageBaseUrl + Paths.get(lineup.getCode(),
				Paths.get(defaultCase.getTypeCode(), defaultCase.getColorCode(), 
				defaultDevice.getCode(), "2A.jpg").toString().replace(File.separator, "-"))
				.toString().replace(File.separator, "/"));
		

		
		Brand fpBrand = brand;
		if (brand.getId() != brand.getFeaturePhotoBrandId())
			Brand.collection.getById(brand.getFeaturePhotoBrandId());
		
		int ctr = 1;
		for (; ctr <= defaultCase.getfeatureImageCount(); ctr++) {
			
			imageUrls.put((2+ctr), staticImageBaseUrl + Paths.get(fpBrand.getCode().toLowerCase(),
					Paths.get(defaultCase.getTypeCode(), defaultCase.getColorCode(), 
					defaultDevice.getCode(), ctr + "-EN.jpg").toString().replace(File.separator, "-"))
					.toString().replace(File.separator, "/"));
		}
		
		// TODO - Add packaging image
		// Find which device is used per product first
		// ctr is outside of loop since the next number will be the packaging
		
		return imageUrls;
	}
	
	public static HashMap<Integer, String> get(Design design, Case cse, Device device) throws Exception {
		
		HashMap<Integer, String> imageUrls = new HashMap<>();
		
		Device defaultDevice = Device.collection.getByCode(
				Configuration.getString("images.default_device"));
		
		Lineup lineup = Lineup.collection.getById(design.getLineupId());
		
		imageUrls.put(1, imageBaseUrl + Paths.get(lineup.getCode(), design.getCode(),
				Paths.get(cse.getTypeCode(), cse.getColorCode(),
						device.getCode(), "1.jpg").toString().replace(File.separator, "-"))
				.toString().replace(File.separator, "/"));
		
		imageUrls.put(2, imageBaseUrl + Paths.get(lineup.getCode(), design.getCode(),
				Paths.get(cse.getTypeCode(), cse.getColorCode(),
						defaultDevice.getCode(), "2-EN.jpg").toString().replace(File.separator, "-"))
				.toString().replace(File.separator, "/"));
		
		return imageUrls;
	}

}
