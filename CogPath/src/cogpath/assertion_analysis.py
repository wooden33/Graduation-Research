"""Java 8 AST assertion locations; unsupported syntax fails explicitly.

This maps standalone JUnit assertions, not arbitrary Java semantic contracts.
Runtime probes are executed in disposable copies by the collaboration worker.
"""
from __future__ import annotations

import hashlib
import re


ASSERTIONS = {"assertEquals", "assertNotEquals", "assertTrue", "assertFalse", "assertNull",
              "assertNotNull", "assertSame", "assertNotSame", "assertArrayEquals", "assertThrows"}


def assertion_catalog(source: str) -> list[dict]:
    """Return source-addressable standalone assertions inside test methods."""
    import javalang
    tree = javalang.parse.parse(source)
    tokens = list(javalang.tokenizer.tokenize(source))
    offsets = [0]
    for match in re.finditer("\n", source):
        offsets.append(match.end())
    revision = hashlib.sha256(source.encode()).hexdigest()
    result = []
    for ancestors, invocation in tree.filter(javalang.tree.MethodInvocation):
        if invocation.member not in ASSERTIONS or not invocation.position or invocation.selectors:
            continue
        methods = [p for p in ancestors if isinstance(p, javalang.tree.MethodDeclaration)]
        if not methods:
            continue
        method = methods[-1]
        if not (method.name.startswith("test") or any(a.name.split(".")[-1] in
                ("Test", "ParameterizedTest", "RepeatedTest") for a in method.annotations)):
            continue
        if not any(isinstance(p, javalang.tree.StatementExpression) and p.expression is invocation
                   for p in ancestors):
            continue
        position = invocation.position
        start = offsets[position.line - 1] + position.column - 1
        relevant = [t for t in tokens if t.position >= position]
        balance, opened, end = 0, False, None
        for token in relevant:
            if token.value == "(":
                balance += 1; opened = True
            elif token.value == ")":
                balance -= 1
            elif token.value == ";" and opened and balance == 0:
                end = offsets[token.position.line - 1] + token.position.column
                break
        if end is None:
            continue
        args = invocation.arguments
        vacuous = (invocation.member in ("assertTrue", "assertFalse") and args
                   and isinstance(args[-1], javalang.tree.Literal)
                   and args[-1].value in ("true", "false"))
        has_message_prefix = (len(args) == 3 and isinstance(args[0], javalang.tree.Literal)
                              and args[0].value.startswith('"'))
        if invocation.member in ("assertEquals", "assertSame") and (len(args) == 2 or has_message_prefix):
            vacuous = vacuous or str(args[-1]) == str(args[-2])
        result.append(dict(id="A-" + revision[:12] + "-" + str(position.line) + "-" + str(position.column),
            test_method=method.name, line=position.line, end_line=source[:end].count("\n") + 1,
            start=start, end=end, expression=source[start:end], member=invocation.member,
            vacuous=bool(vacuous), test_sha256=revision))
    for assertion in result:
        assertion["ambiguous_trace"] = any(other["id"] != assertion["id"] and
            other["test_method"] == assertion["test_method"] and
            max(other["line"], assertion["line"]) <= min(other["end_line"], assertion["end_line"])
            for other in result)
    return result


def instrument_assertion(source: str, assertion: dict, marker: str) -> str:
    """A block preserves conditional execution of an assertion statement."""
    if hashlib.sha256(source.encode()).hexdigest() != assertion["test_sha256"]:
        raise ValueError("Assertion location is stale")
    if not re.fullmatch(r"[A-Za-z0-9:_-]+", marker):
        raise ValueError("Invalid assertion probe marker")
    statement = source[assertion["start"]:assertion["end"]]
    return (source[:assertion["start"]] + '{ System.err.println("' + marker + '"); '
            + statement + " }" + source[assertion["end"]:])
