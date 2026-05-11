package advanced.customwritable;

import org.apache.hadoop.io.WritableComparable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Objects;

/**
 * Comparable writable for storing minimum and maximum amounts per year and country
 * Used in Questão 8
 */
public class ComparableMinMaxWritable implements WritableComparable<ComparableMinMaxWritable> {
    private long minAmount;
    private long maxAmount;

    public ComparableMinMaxWritable() {
        this.minAmount = Long.MAX_VALUE;
        this.maxAmount = Long.MIN_VALUE;
    }

    public ComparableMinMaxWritable(long minAmount, long maxAmount) {
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    public long getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(long minAmount) {
        this.minAmount = minAmount;
    }

    public long getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(long maxAmount) {
        this.maxAmount = maxAmount;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeLong(minAmount);
        out.writeLong(maxAmount);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        minAmount = in.readLong();
        maxAmount = in.readLong();
    }

    @Override
    public int compareTo(ComparableMinMaxWritable other) {
        if (this.minAmount < other.minAmount) {
            return -1;
        } else if (this.minAmount > other.minAmount) {
            return 1;
        }
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ComparableMinMaxWritable that = (ComparableMinMaxWritable) o;
        return minAmount == that.minAmount && maxAmount == that.maxAmount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minAmount, maxAmount);
    }

    @Override
    public String toString() {
        return String.format("Min: %d, Max: %d", minAmount, maxAmount);
    }
}
