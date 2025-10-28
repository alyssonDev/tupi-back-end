package mobi.audax.base.database.table;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

import javax.persistence.JoinColumn;
import javax.persistence.Table;

public class TableName {

    public static String getJPANameTable(Class clazz) {
        Annotation name = clazz.getAnnotation(Table.class);
        if (name != null) {
            return ((Table) name).name();
        }
        return clazz.getSimpleName();
    }

    public static String getJPANameSimpleFiled(Field field) {
        Annotation name = field.getAnnotation(Table.class);
        if (name != null) {
            return ((Table) name).name();
        }
        return field.getName();
    }

    public static String getJPANameJoinFiled(Field field) {
        Annotation name = field.getAnnotation(JoinColumn.class);
        if (name != null) {
            return ((JoinColumn) name).name();
        }
        return field.getName() + "_id";
    }

    public static String getJPAInnerJoinName(Class clazz1, Class clazz2) {
        Annotation name1 = clazz1.getAnnotation(Table.class);
        Annotation name2 = clazz2.getAnnotation(Table.class);
        String nameReturn;
        if (name1 != null) {
            nameReturn = ((Table) name1).name();
        } else {
            nameReturn = clazz1.getSimpleName();
        }
        if (name2 != null) {
            nameReturn = nameReturn + "_" + ((Table) name2).name();
        } else {
            nameReturn = nameReturn + "_" + clazz2.getSimpleName();
        }
        return nameReturn;
    }
}
