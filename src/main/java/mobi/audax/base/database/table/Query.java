package mobi.audax.base.database.table;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.Id;
import javax.persistence.JoinColumn;

import mobi.audax.base.database.facada.TableNameFacada;

public class Query {
	public static String insert(Class clazz, String fileds, String valores) {
		var sql = new StringBuilder();
		sql.append(" INSERT INTO ").append(TableName.getJPANameTable(clazz));
		sql.append("(").append(fileds).append(")");
		sql.append(" VALUES").append("(").append(valores).append(")");
		return sql.toString();
	}

	public static String allFileds(Class clazz) {
		Field[] fields = clazz.getDeclaredFields();
		System.out.println(fields.length);
		List<String> filedsName = new ArrayList();
		for (Field field : fields) {
			System.out.println(field.getName());
			System.out.println(field.isAnnotationPresent(Id.class));
			if (!field.isAnnotationPresent(Id.class)
					|| (field.isAnnotationPresent(Id.class) && field.isAnnotationPresent(JoinColumn.class))) {
				filedsName.add(TableNameFacada.getJPANameFiled(field));
			}
		}
		return filedsName.stream().collect(Collectors.joining(","));
	}

}
