package GoApp.ListingCore;

import GoApp.ListingCore.Model.Language;

public class MissingTitleException extends Exception {
	
	public static enum Title { Brand, Lineup, Design, Case, Device };

	private static final long serialVersionUID = 3596465882377029834L;

	public MissingTitleException(Title title, Language language) {
		super("Missing " + language.name() + " " + title.name() + " title");
	}

	public MissingTitleException(Title title, Language language, String entityName) {
		super("Missing " + language.name() + " " + title.name() + " title for " + entityName);
	}
}
