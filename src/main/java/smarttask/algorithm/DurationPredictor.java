package smarttask.algorithm;

import java.util.List;
import java.util.Optional;

/** Hand-written least-squares linear regression: actual = a*estimated + b. */
public class DurationPredictor {
  public record Point(double estimatedMinutes, double actualMinutes) {}

  public record Model(double slope, double intercept, double rSquared, int points) {
    public double predict(double estimated) {
      return slope * estimated + intercept;
    }
  }

  public Optional<Model> fit(List<Point> points) {
    if (points.size() < 5) return Optional.empty();
    double mx = points.stream().mapToDouble(Point::estimatedMinutes).average().orElse(0);
    double my = points.stream().mapToDouble(Point::actualMinutes).average().orElse(0);
    double num = 0, den = 0;
    for (Point p : points) {
      num += (p.estimatedMinutes() - mx) * (p.actualMinutes() - my);
      den += (p.estimatedMinutes() - mx) * (p.estimatedMinutes() - mx);
    }
    double slope = den == 0 ? 0 : num / den;
    double intercept = my - slope * mx;
    double ssTot = 0, ssRes = 0;
    for (Point p : points) {
      double pred = slope * p.estimatedMinutes() + intercept;
      ssRes += (p.actualMinutes() - pred) * (p.actualMinutes() - pred);
      ssTot += (p.actualMinutes() - my) * (p.actualMinutes() - my);
    }
    double r2 = ssTot == 0 ? 1 : 1 - ssRes / ssTot;
    return Optional.of(new Model(slope, intercept, r2, points.size()));
  }
}
