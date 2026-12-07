package com.team.task_manager.repository.tag;

import static com.team.task_manager.jooq.generated.Tables.TAGS;

import com.team.task_manager.repository.tag.entity.TagDto;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JooqTagRepository implements TagRepository {
    private final DSLContext dsl;

    @Override
    public List<TagDto> findAll() {
        return dsl.select(TAGS.ID, TAGS.NAME, TAGS.OWNER_USER_ID)
                .from(TAGS)
                .orderBy(TAGS.ID)
                .fetch(
                        record -> new TagDto(
                                record.get(TAGS.ID),
                                record.get(TAGS.NAME),
                                record.get(TAGS.OWNER_USER_ID)
                        )
                );
    }

    @Override
    public Optional<TagDto> findById(
            Long tagId
    ) {
        return dsl.select(TAGS.ID, TAGS.NAME, TAGS.OWNER_USER_ID)
                .from(TAGS)
                .where(TAGS.ID.eq(tagId))
                .fetchOptional(
                        record -> new TagDto(
                                record.get(TAGS.ID),
                                record.get(TAGS.NAME),
                                record.get(TAGS.OWNER_USER_ID)
                        )
                );
    }
}
