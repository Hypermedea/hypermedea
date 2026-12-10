package h;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.ASSyntax;
import jason.asSyntax.Term;
import jason.asSyntax.VarTerm;
import org.hypermedea.tools.Identifiers;

import java.net.URI;

/**
 * <p>
 *   <code>resolve_uri(RelativeURI, BaseURI, AbsoluteURI)</code> is true if <code>RelativeURI</code> resolves to <code>AbsoluteURI</code> against <code>BaseURI</code>, following <a href="https://www.rfc-editor.org/info/rfc3986/#section-5">RFC 3986 (section 5)</a>. If no base URI is given, resolution is done against a file URI pointing to <code>.</code> (current folder).
 * </p>
 * <p>
 *   The <code>resolve_uri</code> internal action can be used when inspecting the source URI of some percept, which is always given as an absolute URI.
 * For instance:
 * <pre><code>+!read_all &lt;-
  get("file1.txt") ;
  get("file2.txt") ;
  h.resolve_uri("file1.txt", URI) ;
  // without annotation, Text unifies with the content of file2 
  ?text(Text)[source_uri(URI)] ;
  .print("file1 content: ", Text) .</code></pre>
 * </p>
 */
public class resolve_uri extends DefaultInternalAction {

    /**
     * TODO allow base URI as argument
     */
    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        if (args.length != 2 && args.length != 3) {
            String msg = target.class.getName() + " expects 2 or 3 arguments, " + args.length + " received";
            throw new IllegalArgumentException(msg);
        }

        Term relTerm = args[0];
        Term baseTerm = args.length == 3 ? args[1] : null;
        Term absTerm = args.length == 2 ? args[1] : args[2];

        if (!relTerm.isString()) {
            String msg = target.class.getName() + "'s first argument must be a string";
            throw new IllegalArgumentException(msg);
        }

        if (baseTerm != null && !baseTerm.isString()) {
            String msg = target.class.getName() + "'s second argument must be a string";
            throw new IllegalArgumentException(msg);
        }

        if (!absTerm.isVar() && !absTerm.isString()) {
            String msg = target.class.getName() + "'s last argument must be a string";
            throw new IllegalArgumentException(msg);
        }

        URI relURI = getURI(relTerm);
        URI baseURI = getURI(baseTerm);
        URI absURI = baseURI.resolve(relURI);

        if (absTerm.isVar()) {
            un.bind((VarTerm) absTerm, ASSyntax.createString(absURI));
            return true;
        } else {
            String lex = Identifiers.getLexicalForm(absTerm);
            return lex.equals(absURI.toString());
        }
    }

    private URI getURI(Term t) {
        if (t == null) return Identifiers.getFileIRI(".");
        else return URI.create(Identifiers.getLexicalForm(t));
    }

}
