public class ResearchAssociate extends Employee {
	public String _fieldOfStudy;
	List<Institute> _institutes;
	List<Participation> _work;

	public void setHours(Project aProject, int aHours) {
		throw new UnsupportedOperationException();
	}

	public int totalHours() {
		throw new UnsupportedOperationException();
	}
}