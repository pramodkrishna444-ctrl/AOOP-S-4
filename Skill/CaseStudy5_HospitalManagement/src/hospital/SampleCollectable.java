package hospital;

/**
 * ISP role interface only for pathology tests requiring biological specimen collection.
 */
public interface SampleCollectable {
    String getRequiredSampleType();
}
