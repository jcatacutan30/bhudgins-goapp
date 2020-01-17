package GoApp.ListingCore.Generation;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import GoApp.ListingCore.TitleException;

public class Title {

	public static String generate(Collection<String> brands,
			Collection<String> lineups, Collection<String> designs,
			Collection<String> cases, String deviceTitle) throws TitleException {
		return generate(brands, lineups, designs, cases, deviceTitle, -1);
	}
	
	public static String generate(Collection<String> brands,
			Collection<String> lineups, Collection<String> designs,
			Collection<String> cases, String deviceTitle, int limit) throws TitleException {
		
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
