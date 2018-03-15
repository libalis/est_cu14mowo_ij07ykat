package e2c.middleend.optimizer.data;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the information that is computed in an analysis pass. Typically, an analysis pass maps
 * program entities (e.g., IR instructions) to some data flow information (e.g., sets of live
 * variables).
 *
 * @param <E> the type of the program entities for which data flow information is computed
 * @param <R> the type of the data flow information for each program entity
 */
public abstract class AnalysisResult<E, R> {

  private final Map<E, R> analysisResult;

  /**
   * Creates a new (empty) instance.
   */
  public AnalysisResult() {
    this.analysisResult = new HashMap<E, R>();
  }

  /**
   * Returns whether data flow information was computed for a certain program entity.
   *
   * @param entity  the program entity that should be checked
   * @return        true, if some data flow information was computed for the program entity
   */
  public final boolean hasResultFor(final E entity) {
    return this.analysisResult.containsKey(entity);
  }

  /**
   * Returns the data flow information that was computed for a certain program entity.
   *
   * @param entity  the program entity for which the data flow information should be returned
   * @return        the data flow information that was computed for the given program entity (or
   *                null if no information was computed)
   */
  public final R resultFor(final E entity) {
    return this.analysisResult.get(entity);
  }

  /**
   * Stores the computed data flow information for a given program entity.
   *
   * @param entity  the program entity for which the data flow information should be stored
   * @param result  the data flow information that should be stored for the given program entity
   */
  public final void putResult(final E entity, final R result) {
    this.analysisResult.put(entity, result);
  }

  /**
   * Stores the computed data flow information for multiple program entities at once.
   *
   * @param results the computed data flow information for multiple program entities
   */
  public final void putAllResults(final Map<E, R> results) {
    this.analysisResult.putAll(results);
  }

}
