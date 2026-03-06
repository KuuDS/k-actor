# DOCS DIRECTORY KNOWLEDGE BASE

**Generated:** Thu Mar 05 2026
**Commit:** Unknown (working directory)
**Branch:** Unknown

## OVERVIEW
Documentation directory containing project requirements and design specifications.

## STRUCTURE
```
docs/
└── actor-framework-requirements.md    # Core requirements document (draft)
```

## WHERE TO LOOK
| Task | Location | Notes |
|------|----------|-------|
| Requirements | actor-framework-requirements.md | Contains core framework requirements, constraints, and open questions |

## CONVENTIONS
- Documentation written in Chinese with technical terms in English
- Uses markdown format without YAML frontmatter
- Requirements organized by sections: Background, Scope, Constraints, Core Requirements, etc.

## ANTI-PATTERNS (THIS PROJECT)
- Do not extend implementation details beyond documented requirements
- Do not couple to ThingsBoard data/message definitions
- Do not integrate DI containers into core framework
- Do not implement Pub/Sub or send/reply messaging patterns

## UNIQUE STYLES
- Requirements document includes explicit "待澄清项" (open questions) sections
- Clear separation between included/excluded features in current phase
- References ThingsBoard concepts while maintaining independent implementation