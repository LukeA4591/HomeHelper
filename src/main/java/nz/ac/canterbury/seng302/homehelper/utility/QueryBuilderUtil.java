package nz.ac.canterbury.seng302.homehelper.utility;

//https://medium.com/@tejas-mr/creating-a-dynamic-query-builder-in-java-a-step-by-step-guide-d3a0253e6986

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QueryBuilderUtil {
    private String column;
    private String table;
    private List<String> conditions;

    public QueryBuilderUtil() {
        this.column = "";
        this.table = "";
        this.conditions = new ArrayList<>();
    }

    public QueryBuilderUtil select(String column) {
        this.column = column;
        return this;
    }

    public QueryBuilderUtil from(String table) {
        this.table = table;
        return this;
    }

    public QueryBuilderUtil where(String... conditions) {
        this.conditions.addAll(Arrays.asList(conditions));
        return this;
    }

    public String build() {
        StringBuilder query = new StringBuilder();
        query.append("SELECT ");
        query.append(column);
        query.append(" FROM ");
        query.append(table);

        if (!conditions.isEmpty()) {
            query.append(" WHERE ");
            for (int i = 0; i < conditions.size(); i++) {
                query.append(conditions.get(i));
                if (i < conditions.size() - 1) {
                    query.append(" AND ");
                }
            }
        }
        return query.toString();
    }

}
