TEX      = main
BUILD    = build
PDF      = $(TEX).pdf
LATEXMK  = latexmk
FLAGS    = -pdf -interaction=nonstopmode -halt-on-error -outdir=$(BUILD)

.PHONY: all clean distclean

all: $(PDF)

$(PDF): $(TEX).tex $(wildcard sections/*.tex) $(wildcard tikz/*.tex)
	@mkdir -p $(BUILD)
	$(LATEXMK) $(FLAGS) $(TEX).tex
	cp $(BUILD)/$(PDF) $(PDF)

clean:
	rm -rf $(BUILD)

distclean: clean
	rm -f $(PDF)
