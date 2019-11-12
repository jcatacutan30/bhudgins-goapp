package GoApp.ListingCore;

import GoApp.ListingCore.Model.Language;

public class MissingDescriptionException extends Exception {

	private static final long serialVersionUID = -7950293561412813239L;

	public MissingDescriptionException(Long brandId, Long caseId, Language language) {
		super("Missing description for " + language.name()
				+ " brandId=" + brandId + ", caseId=" + caseId);
	}
}
