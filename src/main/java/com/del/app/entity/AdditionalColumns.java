package com.del.app.entity;

import com.vladmihalcea.hibernate.type.json.JsonStringType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.TypeDef;

import javax.persistence.MappedSuperclass;
import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@MappedSuperclass
@TypeDef(name = "json", typeClass = JsonStringType.class)
public class AdditionalColumns implements Serializable {
    String column;
    String value;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AdditionalColumns that = (AdditionalColumns) o;
        return Objects.equals(column, that.column) && Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(column, value);
    }
}