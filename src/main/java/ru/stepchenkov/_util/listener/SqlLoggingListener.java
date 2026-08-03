package ru.stepchenkov._util.listener;

import lombok.extern.slf4j.Slf4j;
import org.jooq.DSLContext;
import org.jooq.ExecuteContext;
import org.jooq.ExecuteListener;
import org.jooq.conf.Settings;
import org.jooq.impl.DSL;

@Slf4j
public class SqlLoggingListener implements ExecuteListener {

    @Override
    public void executeStart(ExecuteContext ctx) {
        Settings settings = new Settings().withRenderFormatted(true);
        DSLContext create = DSL.using(ctx.dialect(), settings);

        if (ctx.query() != null) {
            log.debug("SQL:\n{}", create.renderInlined(ctx.query()));
        } else if (ctx.routine() != null) {
            log.debug("Routine:\n{}", create.renderInlined(ctx.routine()));
        } else if (ctx.batchSQL() != null) {
            for (String sql : ctx.batchSQL()) {
                log.debug("Batch SQL:\n{}", sql);
            }
        }
    }
}
