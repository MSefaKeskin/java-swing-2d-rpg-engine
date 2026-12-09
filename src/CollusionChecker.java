public class CollusionChecker {
    private Collusion[] collusions;
    
    public CollusionChecker(Collusion[] collusions) {
        this.collusions = collusions;
    }
    
    public boolean collidesWith(int x, int y) {
        for (Collusion i : collusions) {
            if (i.collidesWith(x, y))
                return true;
        }
        return false;
    }

}
