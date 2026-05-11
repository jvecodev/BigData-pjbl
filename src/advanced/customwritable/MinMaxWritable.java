package advanced.customwritable;

import org.apache.hadoop.io.Writable;
import org.apache.hadoop.io.WritableComparable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Objects;

/**
 * Custom writable for storing minimum and maximum prices
 * Used in Questão 6
 */
public class MinMaxWritable implements WritableComparable<MinMaxWritable> {
    private long minPrice;
    private long maxPrice;

    public MinMaxWritable() {
        this.minPrice = Long.MAX_VALUE;
        this.maxPrice = Long.MIN_VALUE;
    }

    public MinMaxWritable(long minPrice, long maxPrice) {
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public long getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(long minPrice) {
        this.minPrice = minPrice;
    }

    public long getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(long maxPrice) {
        this.maxPrice = maxPrice;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeLong(minPrice);
        out.writeLong(maxPrice);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        minPrice = in.readLong();
        maxPrice = in.readLong();
    }

    @Override
    public int compareTo(MinMaxWritable other) {
        if (this.minPrice < other.minPrice) {
            return -1;
        } else if (this.minPrice > other.minPrice) {
            return 1;
        }
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MinMaxWritable that = (MinMaxWritable) o;
        return minPrice == that.minPrice && maxPrice == that.maxPrice;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minPrice, maxPrice);
    }

    @Override
    public String toString() {
        return String.format("Min: %d, Max: %d", minPrice, maxPrice);
    }
}
