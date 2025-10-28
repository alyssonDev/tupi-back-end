package mobi.audax.base.database.facada;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

import javax.persistence.JoinColumn;

import mobi.audax.base.database.table.TableName;

public class TableNameFacada {

	public static String getJPANameFiled(Field field) {
		Annotation name = field.getAnnotation(JoinColumn.class);
		System.out.println(name);
		if (name != null) {
			return TableName.getJPANameJoinFiled(field);
		} else {
			return TableName.getJPANameSimpleFiled(field);
		}
	}

}
