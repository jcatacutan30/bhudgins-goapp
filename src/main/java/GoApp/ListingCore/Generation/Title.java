package GoApp.ListingCore.Generation;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import GoApp.ListingCore.TitleException;

public class Title {
	
	protected static Map<String, String> brandTitlesRevision = new HashMap<>();

	public static String generate(Collection<String> brands,
			Collection<String> lineups, Collection<String> designs,
			Collection<String> cases, String deviceTitle) throws TitleException {
		return generate(brands, lineups, designs, cases, deviceTitle, -1);
	}
	
	private static void fillBrandTitles() {
		
		brandTitlesRevision.put("AC/DC ACDC", "AC/DC");
		brandTitlesRevision.put("Arizona State University ASU", "Arizona State University (ASU)");
		brandTitlesRevision.put("University Of Central Florida UCF", "University Of Central Florida (UCF)");
		brandTitlesRevision.put("Florida State University FSU", "Florida State University (FSU)");
		brandTitlesRevision.put("University Of Illinois U Of I", "University Of Illinois (U Of I)");
		brandTitlesRevision.put("Louisiana State University LSU", "Louisiana State University (LSU)");
		brandTitlesRevision.put("University Of Florida UF", "University Of Florida (UF)");
		brandTitlesRevision.put("Auburn University AU", "Auburn University (AU)");
		brandTitlesRevision.put("Pennsylvania State University PSU", "Pennsylvania State University (PSU)");
		brandTitlesRevision.put("University Of Alabama UA", "University Of Alabama (UA)");
		brandTitlesRevision.put("University of Oklahoma OU", "University of Oklahoma (OU)");
		brandTitlesRevision.put("University Of Tennessee UTK", "University Of Tennessee (UTK)");
		brandTitlesRevision.put("University Of Florida UF", "University Of Florida (UF)");
	}
	
	public static String generate(Collection<String> brands,
			Collection<String> lineups, Collection<String> designs,
			Collection<String> cases, String deviceTitle, int limit) throws TitleException {
		
		if (brandTitlesRevision.size() == 0)
			fillBrandTitles();
		
		if (designs == null) {
			designs = new ArrayList<>();
			designs.add("");
		}
		
		if (cases == null) {
			cases = new ArrayList<>();
			cases.add("");
		}
		
		if (deviceTitle == null)
			deviceTitle = "";
		
		List<String> brandTitles = sortByLength(brands);
		List<String> lineupTitles = sortByLength(lineups);
		List<String> designTitles = sortByLength(designs);
		List<String> caseTitles = sortByLength (cases);
		
		String title = null;
		
		for (String caseTitle : caseTitles) {
			for (String brandTitle : brandTitles) {
				
				for (Entry<String, String> keyVal : brandTitlesRevision.entrySet()) 
					brandTitle = brandTitle.replace(keyVal.getKey(), keyVal.getValue());
				
				for (String designTitle : designTitles) {
					for (String lineupTitle : lineupTitles) {
						
						title = brandTitle + " " + lineupTitle + " "
								+ designTitle + " " + caseTitle + " " + deviceTitle;
						title = title.strip();
						
						if (limit < 1) return title;
						if (title.length() <= limit) return title;
					}
				}
			}
		}
		
		if (title.length() <= limit) {
			throw new TitleException("Unable to reduce title length - \""
					+ title + "\" (" + title.length() + ")");
		}
		
		return title;
	}
	
	public static String urlize(String str) {
		return URLEncoder.encode(
				str.replace(" ", "-")
				.replace("'", "")
				.replace("/", "-")
				.toLowerCase(), StandardCharsets.UTF_8);
	}
	
	private static List<String> sortByLength(Collection<String> collection) {
		
		List<String> sorted = new ArrayList<>(collection);
		sorted.sort(new Comparator<String>() {
			@Override
			public int compare(String str1, String str2) {
				if (str1.length() > str2.length()) return -1;
				else if (str1.length() < str2.length()) return 1;
				else return 0;
			}
		});
		return sorted;
	}
}
