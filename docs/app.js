(() => {
  const SVG_NS = 'http://www.w3.org/2000/svg';

  const PET_PATHS = {
    shadow: 'M 68 175 A 32 7 0 1 0 132 175 A 32 7 0 1 0 68 175 Z',
    tailCat: 'M 118 148 C 142 151 162 137 165 112 C 166 101 154 98 151 109 C 148 124 136 135 117 139 Z',
    tailCurl: 'M 118 144 C 142 145 156 125 147 110 C 140 100 125 107 129 119 C 131 126 124 133 117 134 Z',
    tailWag: 'M 118 146 C 138 146 154 132 157 114 C 158 106 148 104 145 112 C 141 123 131 132 117 136 Z',
    backPaws: 'M 81 144 L 78 164 C 77 171 81 174 87 174 C 93 174 96 170 95 163 L 94 144 Z M 106 144 L 105 163 C 104 170 107 174 113 174 C 119 174 123 171 122 164 L 119 144 Z',
    pawSocks: 'M 79 166 C 79 171 82 172 87 172 C 91 172 94 170 94 166 Z M 106 166 C 106 170 109 172 113 172 C 118 172 121 171 121 166 Z',
    body: 'M 80 118 C 80 106 88 103 100 103 C 112 103 120 106 120 118 L 124 140 C 125 151 116 156 100 156 C 84 156 75 151 76 140 Z',
    chinShadow: 'M 82 110 Q 100 120 118 110 Q 100 114 82 110 Z',
    belly: 'M 87 132 A 13 17 0 1 0 113 132 A 13 17 0 1 0 87 132 Z',
    collar: 'M 82 108 Q 100 116 118 108',
    collarBell: 'M 95.5 115 A 4.5 4.5 0 1 0 104.5 115 A 4.5 4.5 0 1 0 95.5 115 Z',
    frontPaws: 'M 81 115 C 71 121 67 134 71 143 C 74 148 81 146 83 138 C 84 130 83 122 81 115 Z M 119 115 C 129 121 133 134 129 143 C 126 148 119 146 117 138 C 116 130 117 122 119 115 Z',
    earsCat: 'M 50 64 C 44 43 47 21 56 18 C 66 15 79 29 86 44 Z M 150 64 C 156 43 153 21 144 18 C 134 15 121 29 114 44 Z',
    earsCatInner: 'M 55 55 C 52 41 54 28 59 26 C 65 25 73 34 78 45 Z M 145 55 C 148 41 146 28 141 26 C 135 25 127 34 122 45 Z',
    earsDogPointed: 'M 49 65 C 43 42 48 18 59 17 C 70 16 80 32 85 45 Z M 151 65 C 157 42 152 18 141 17 C 130 16 120 32 115 45 Z',
    earsDogPointedInner: 'M 55 56 C 52 41 55 26 61 25 C 67 25 74 36 78 46 Z M 145 56 C 148 41 145 26 139 25 C 133 25 126 36 122 46 Z',
    earsDogFloppy: 'M 54 53 C 40 53 33 72 37 92 C 40 102 51 100 53 88 C 55 76 57 65 54 53 Z M 146 53 C 160 53 167 72 163 92 C 160 102 149 100 147 88 C 145 76 143 65 146 53 Z',
    earsDogButton: 'M 52 60 C 40 46 41 27 52 25 C 64 23 76 34 80 46 Z M 148 60 C 160 46 159 27 148 25 C 136 23 124 34 120 46 Z',
    head: 'M 45 81 C 45 52 67 39 100 39 C 133 39 155 52 155 81 C 155 101 137 113 100 113 C 63 113 45 101 45 81 Z',
    headHighlight: 'M 66 53 Q 100 42 134 53 Q 100 47 66 53 Z',
    muzzle: 'M 80 94 C 80 86 90 83 100 86 C 110 83 120 86 120 94 C 120 103 110 107 100 104 C 90 107 80 103 80 94 Z',
    markTabby: 'M 92 43 L 92 55 M 100 41 L 100 57 M 108 43 L 108 55 M 49 77 L 61 80 M 51 86 L 62 87 M 151 77 L 139 80 M 149 86 L 138 87',
    markSpots: 'M 60 56 A 9 7 0 1 0 78 56 A 9 7 0 1 0 60 56 Z M 128 62 A 7 6 0 1 0 142 62 A 7 6 0 1 0 128 62 Z M 104 126 A 8 7 0 1 0 120 126 A 8 7 0 1 0 104 126 Z M 80 138 A 6 5 0 1 0 92 138 A 6 5 0 1 0 80 138 Z',
    markMask: 'M 80 92 A 20 13 0 1 0 120 92 A 20 13 0 1 0 80 92 Z',
    cheeks: 'M 52 90 A 8.5 4.5 0 1 0 69 90 A 8.5 4.5 0 1 0 52 90 Z M 131 90 A 8.5 4.5 0 1 0 148 90 A 8.5 4.5 0 1 0 131 90 Z',
    eyesOpen: 'M 68 75 A 9 10.5 0 1 0 86 75 A 9 10.5 0 1 0 68 75 Z M 114 75 A 9 10.5 0 1 0 132 75 A 9 10.5 0 1 0 114 75 Z',
    eyesIris: 'M 70 78 A 7 7 0 0 0 84 78 A 7 4 0 0 1 70 78 Z M 116 78 A 7 7 0 0 0 130 78 A 7 4 0 0 1 116 78 Z',
    eyesLash: 'M 66 70 Q 76 62 86 69 M 134 70 Q 124 62 114 69',
    eyesHighlight: 'M 70 70 A 3.2 3.6 0 1 0 76.4 70 A 3.2 3.6 0 1 0 70 70 Z M 116 70 A 3.2 3.6 0 1 0 122.4 70 A 3.2 3.6 0 1 0 116 70 Z M 79 79 A 1.5 1.5 0 1 0 82 79 A 1.5 1.5 0 1 0 79 79 Z M 125 79 A 1.5 1.5 0 1 0 128 79 A 1.5 1.5 0 1 0 125 79 Z',
    eyesHappy: 'M 68 79 Q 77 67 86 79 M 114 79 Q 123 67 132 79',
    eyesClosed: 'M 68 78 Q 77 84 86 78 M 114 78 Q 123 84 132 78',
    noseCat: 'M 96 87 Q 100 85 104 87 Q 102 91 100 91 Q 98 91 96 87 Z',
    noseDog: 'M 94 86 Q 100 83 106 86 Q 104 92 100 92 Q 96 92 94 86 Z',
    noseHighlight: 'M 97.5 86.5 A 1.2 0.9 0 1 0 99.9 86.5 A 1.2 0.9 0 1 0 97.5 86.5 Z',
    mouthNeutral: 'M 92 95 Q 96 99 100 94 Q 104 99 108 95',
    mouthSmile: 'M 89 94 Q 95 102 100 94 Q 105 102 111 94',
    mouthTongue: 'M 96 97 Q 100 105 104 97 Z',
    mouthChew: 'M 95 98 A 5 4 0 1 0 105 98 A 5 4 0 1 0 95 98 Z',
    fxHeart: 'M 166 46 C 156 39 154 31 159 27 C 162 24 165 26 166 29 C 167 26 170 24 173 27 C 178 31 176 39 166 46 Z',
    fxCrumbs: 'M 81 105 A 2.8 2.4 0 1 0 86.6 105 A 2.8 2.4 0 1 0 81 105 Z M 113 106 A 2.6 2.2 0 1 0 118.2 106 A 2.6 2.2 0 1 0 113 106 Z M 87 112 A 2 2 0 1 0 91 112 A 2 2 0 1 0 87 112 Z M 109 112 A 2.2 1.8 0 1 0 113.4 112 A 2.2 1.8 0 1 0 109 112 Z',
    fxBubbles: 'M 34 74 A 8 8 0 1 0 50 74 A 8 8 0 1 0 34 74 Z M 150 66 A 10 10 0 1 0 170 66 A 10 10 0 1 0 150 66 Z M 142 94 A 6 6 0 1 0 154 94 A 6 6 0 1 0 142 94 Z M 44 104 A 5 5 0 1 0 54 104 A 5 5 0 1 0 44 104 Z',
    fxSparkle: 'M 34 26 Q 34 34 42 34 Q 34 34 34 42 Q 34 34 26 34 Q 34 34 34 26 Z M 166 52 Q 166 58 172 58 Q 166 58 166 64 Q 166 58 160 58 Q 166 58 166 52 Z',
    fxZzz: 'M 155 36 L 165 36 L 155 46 L 165 46 M 167 22 L 179 22 L 167 34 L 179 34 M 178 10 L 191 10 L 178 22 L 191 22'
  };

  const PRESETS = [
    { id: 'cat_tabby_grey', name: 'Grey Tabby', defaultName: 'Meow', species: 'cat', fur: '#838996', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#474C57', iris: '#3E3B46', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'TABBY', collar: false },
    { id: 'cat_tabby_ginger', name: 'Ginger Tabby', defaultName: 'Mew', species: 'cat', fur: '#F4B183', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#D97B48', iris: '#4B7A47', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'TABBY', collar: true },
    { id: 'cat_tuxedo', name: 'Tuxedo', defaultName: 'Oreo', species: 'cat', fur: '#363A44', belly: '#FFFFFF', outline: '#1E1D24', cheeks: '#F29CA3', accent: '#FFD166', marking: '#363A44', iris: '#4CAF50', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: true },
    { id: 'cat_calico', name: 'Calico', defaultName: 'Patches', species: 'cat', fur: '#FFF8EE', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#E68A4C', iris: '#5A4332', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'SPOTS', collar: false },
    { id: 'cat_siamese', name: 'Siamese', defaultName: 'Mochi', species: 'cat', fur: '#F3E4D0', belly: '#FFFDF8', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#6B4B3A', iris: '#4FA8E8', nose: '#5C3B2E', ear: 'CAT', tail: 'CAT', mark: 'PUG_MASK', collar: true },
    { id: 'cat_russian_blue', name: 'Russian Blue', defaultName: 'Luna', species: 'cat', fur: '#8FA2B8', belly: '#DCE4EE', outline: '#272C36', cheeks: '#F29CA3', accent: '#FFD166', marking: '#63768D', iris: '#66BB6A', nose: '#5C6470', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: false },
    { id: 'cat_ragdoll', name: 'Ragdoll', defaultName: 'Cloud', species: 'cat', fur: '#FAF2E8', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#917A6D', iris: '#5AB4EB', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'PUG_MASK', collar: false },
    { id: 'cat_bengal', name: 'Bengal', defaultName: 'Leo', species: 'cat', fur: '#E6AC5B', belly: '#FFF4DE', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#7A471E', iris: '#5C8D3E', nose: '#C96D5B', ear: 'CAT', tail: 'CAT', mark: 'SPOTS', collar: false },
    { id: 'cat_void', name: 'Midnight Cat', defaultName: 'Salem', species: 'cat', fur: '#2E2A38', belly: '#433E52', outline: '#15131B', cheeks: '#E57A87', accent: '#FFD166', marking: '#1E1B26', iris: '#FFCA3A', nose: '#4B4357', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: true },
    { id: 'cat_persian', name: 'Snow Persian', defaultName: 'Pearl', species: 'cat', fur: '#FFFFFF', belly: '#FFF7F2', outline: '#3B3438', cheeks: '#F4A6AE', accent: '#FFD166', marking: '#E8DDD6', iris: '#5CB8E4', nose: '#F28B96', ear: 'CAT', tail: 'CAT', mark: 'NONE', collar: true },
    { id: 'dog_shiba', name: 'Shiba Inu', defaultName: 'Biscuit', species: 'dog', fur: '#E59148', belly: '#FFF7EC', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#C46C28', iris: '#3B281B', nose: '#2D2A32', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: true },
    { id: 'dog_corgi', name: 'Corgi', defaultName: 'Waffles', species: 'dog', fur: '#EDA655', belly: '#FFFFFF', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#D18232', iris: '#3E291C', nose: '#2D2A32', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: false },
    { id: 'dog_golden', name: 'Golden Pup', defaultName: 'Sunny', species: 'dog', fur: '#F3C36B', belly: '#FFF6DE', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#D9A348', iris: '#422E1E', nose: '#332419', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'NONE', collar: true },
    { id: 'dog_husky', name: 'Husky', defaultName: 'Koda', species: 'dog', fur: '#758294', belly: '#FFFFFF', outline: '#242933', cheeks: '#F29CA3', accent: '#5BC0F8', marking: '#4A5463', iris: '#5BC0F8', nose: '#242933', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: false },
    { id: 'dog_beagle', name: 'Beagle', defaultName: 'Bagel', species: 'dog', fur: '#D28B52', belly: '#FFFDF8', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#53392A', iris: '#3A271C', nose: '#2D2A32', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'SPOTS', collar: false },
    { id: 'dog_pug', name: 'Pug', defaultName: 'Pudge', species: 'dog', fur: '#E7CFAF', belly: '#F7ECE0', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#FFD166', marking: '#463B36', iris: '#322925', nose: '#2D2A32', ear: 'DOG_BUTTON', tail: 'DOG_CURL', mark: 'PUG_MASK', collar: true },
    { id: 'dog_dalmatian', name: 'Dalmatian', defaultName: 'Pepper', species: 'dog', fur: '#FFFFFF', belly: '#FFFDFB', outline: '#262429', cheeks: '#F29CA3', accent: '#FF6B6B', marking: '#2A2729', iris: '#2A2729', nose: '#262429', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'SPOTS', collar: true },
    { id: 'dog_frenchie', name: 'Frenchie', defaultName: 'Louie', species: 'dog', fur: '#EEDEC9', belly: '#FFF9F2', outline: '#2D2A32', cheeks: '#F29CA3', accent: '#5FA8D3', marking: '#5D524D', iris: '#362E2B', nose: '#2D2A32', ear: 'DOG_BUTTON', tail: 'DOG_CURL', mark: 'PUG_MASK', collar: false },
    { id: 'dog_choco_lab', name: 'Choco Lab', defaultName: 'Cocoa', species: 'dog', fur: '#85553B', belly: '#A87456', outline: '#261B15', cheeks: '#E58F94', accent: '#FFD166', marking: '#5D3926', iris: '#311D13', nose: '#261B15', ear: 'DOG_FLOPPY', tail: 'DOG_WAG', mark: 'NONE', collar: true },
    { id: 'dog_samoyed', name: 'Samoyed', defaultName: 'Marshmallow', species: 'dog', fur: '#FFFFFF', belly: '#FFF9F6', outline: '#352F33', cheeks: '#F4A6AE', accent: '#FFD166', marking: '#EBE4DE', iris: '#3C3330', nose: '#352F33', ear: 'DOG_POINTED', tail: 'DOG_CURL', mark: 'NONE', collar: true }
  ];

  function svgEl(tag, attrs = {}) {
    const el = document.createElementNS(SVG_NS, tag);
    for (const [k, v] of Object.entries(attrs)) {
      el.setAttribute(k, String(v));
    }
    return el;
  }

  function populatePetSvg(svgRoot, preset, mood = 'happy') {
    const frag = document.createDocumentFragment();
    const tailPath = preset.tail === 'DOG_CURL'
      ? PET_PATHS.tailCurl
      : preset.tail === 'DOG_WAG'
        ? PET_PATHS.tailWag
        : PET_PATHS.tailCat;

    const earOuter = preset.ear === 'DOG_POINTED'
      ? PET_PATHS.earsDogPointed
      : preset.ear === 'DOG_FLOPPY'
        ? PET_PATHS.earsDogFloppy
        : preset.ear === 'DOG_BUTTON'
          ? PET_PATHS.earsDogButton
          : PET_PATHS.earsCat;

    const earInner = preset.ear === 'DOG_POINTED'
      ? PET_PATHS.earsDogPointedInner
      : preset.ear === 'CAT'
        ? PET_PATHS.earsCatInner
        : '';

    const nosePath = preset.species === 'dog' ? PET_PATHS.noseDog : PET_PATHS.noseCat;

    frag.appendChild(svgEl('path', { d: PET_PATHS.shadow, fill: 'rgba(45, 42, 50, 0.16)' }));

    const tailG = svgEl('g', { class: 'mw-pet-tail' });
    tailG.appendChild(svgEl('path', {
      d: tailPath,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '4.8',
      'stroke-linejoin': 'round'
    }));
    frag.appendChild(tailG);

    frag.appendChild(svgEl('path', {
      d: PET_PATHS.backPaws,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '4.4',
      'stroke-linejoin': 'round'
    }));
    frag.appendChild(svgEl('path', { d: PET_PATHS.pawSocks, fill: preset.belly }));

    const bodyG = svgEl('g', { class: 'mw-pet-body' });
    bodyG.appendChild(svgEl('path', {
      d: PET_PATHS.body,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '5',
      'stroke-linejoin': 'round'
    }));
    bodyG.appendChild(svgEl('path', { d: PET_PATHS.belly, fill: preset.belly }));
    bodyG.appendChild(svgEl('path', { d: PET_PATHS.chinShadow, fill: preset.outline, 'fill-opacity': '0.12' }));
    if (preset.collar) {
      bodyG.appendChild(svgEl('path', {
        d: PET_PATHS.collar,
        fill: 'none',
        stroke: preset.accent,
        'stroke-width': '5',
        'stroke-linecap': 'round'
      }));
      bodyG.appendChild(svgEl('path', {
        d: PET_PATHS.collarBell,
        fill: '#FFD166',
        stroke: preset.outline,
        'stroke-width': '2.4'
      }));
    }
    bodyG.appendChild(svgEl('path', {
      d: PET_PATHS.frontPaws,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '4.4',
      'stroke-linejoin': 'round'
    }));
    frag.appendChild(bodyG);

    const headG = svgEl('g', { class: 'mw-pet-head' });
    const earsG = svgEl('g', { class: 'mw-pet-ears' });
    earsG.appendChild(svgEl('path', {
      d: earOuter,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '5',
      'stroke-linejoin': 'round'
    }));
    if (earInner) {
      earsG.appendChild(svgEl('path', { d: earInner, fill: preset.cheeks, 'fill-opacity': '0.65' }));
    }
    headG.appendChild(earsG);

    headG.appendChild(svgEl('path', {
      d: PET_PATHS.head,
      fill: preset.fur,
      stroke: preset.outline,
      'stroke-width': '5',
      'stroke-linejoin': 'round'
    }));
    headG.appendChild(svgEl('path', { d: PET_PATHS.headHighlight, fill: '#FFFFFF', 'fill-opacity': '0.28' }));

    if (preset.mark === 'SPOTS') {
      headG.appendChild(svgEl('path', { d: PET_PATHS.markSpots, fill: preset.marking }));
    } else if (preset.mark === 'PUG_MASK') {
      headG.appendChild(svgEl('path', { d: PET_PATHS.markMask, fill: preset.marking, 'fill-opacity': '0.88' }));
    }

    headG.appendChild(svgEl('path', { d: PET_PATHS.muzzle, fill: preset.belly }));
    if (preset.mark === 'TABBY') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.markTabby,
        fill: 'none',
        stroke: preset.marking,
        'stroke-width': '3.6',
        'stroke-linecap': 'round'
      }));
    }
    headG.appendChild(svgEl('path', { d: PET_PATHS.cheeks, fill: preset.cheeks, 'fill-opacity': '0.72' }));

    if (mood === 'happy' || mood === 'petting') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.eyesHappy,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '5.2',
        'stroke-linecap': 'round'
      }));
    } else if (mood === 'eating' || mood === 'sleep') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.eyesClosed,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '4.6',
        'stroke-linecap': 'round'
      }));
    } else {
      headG.appendChild(svgEl('path', { d: PET_PATHS.eyesOpen, fill: preset.outline }));
      headG.appendChild(svgEl('path', { d: PET_PATHS.eyesIris, fill: preset.iris }));
      headG.appendChild(svgEl('path', { d: PET_PATHS.eyesHighlight, fill: '#FFFFFF' }));
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.eyesLash,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '3.2',
        'stroke-linecap': 'round'
      }));
    }

    headG.appendChild(svgEl('path', { d: nosePath, fill: preset.nose }));
    headG.appendChild(svgEl('path', { d: PET_PATHS.noseHighlight, fill: '#FFFFFF' }));

    if (mood === 'eating') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthChew,
        fill: '#F28B96',
        stroke: preset.outline,
        'stroke-width': '3.2'
      }));
    } else if (mood === 'sleep' || mood === 'neutral') {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthNeutral,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '3.8',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round'
      }));
    } else {
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthSmile,
        fill: 'none',
        stroke: preset.outline,
        'stroke-width': '3.8',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round'
      }));
      headG.appendChild(svgEl('path', {
        d: PET_PATHS.mouthTongue,
        fill: '#F28B96',
        stroke: preset.outline,
        'stroke-width': '2.4'
      }));
    }

    frag.appendChild(headG);

    if (mood === 'petting' || mood === 'happy') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxHeart,
        fill: preset.cheeks,
        stroke: preset.outline,
        'stroke-width': '2.8'
      }));
    } else if (mood === 'eating') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxCrumbs,
        fill: '#D97B48',
        stroke: preset.outline,
        'stroke-width': '2'
      }));
    } else if (mood === 'clean') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxBubbles,
        fill: '#D8F3FF',
        'fill-opacity': '0.85',
        stroke: '#5FA8D3',
        'stroke-width': '2.8'
      }));
    } else if (mood === 'ball') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxSparkle,
        fill: preset.accent
      }));
    } else if (mood === 'sleep') {
      frag.appendChild(svgEl('path', {
        class: 'mw-fx',
        d: PET_PATHS.fxZzz,
        fill: 'none',
        stroke: '#5FA8D3',
        'stroke-width': '3.2',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round'
      }));
    }

    svgRoot.replaceChildren(frag);
  }

  const phoneEl = document.getElementById('hero-phone');
  const stagePetEl = document.getElementById('hero-pet-svg');
  const roamerSvgEl = document.getElementById('overlay-roamer-svg');
  const roamerWrapEl = document.getElementById('overlay-roamer');
  const moodTagEl = document.getElementById('pet-mood-tag');
  const titleEl = document.getElementById('hero-pet-title');
  const skyBtn = document.getElementById('toggle-sky-btn');
  const breedStrip = document.getElementById('hero-breed-strip');
  const catalogGrid = document.getElementById('breed-grid');
  const tabCats = document.getElementById('tab-cats');
  const tabDogs = document.getElementById('tab-dogs');
  const meadowBgSvg = document.getElementById('meadow-bg-svg');

  const statBars = {
    hunger: { val: 85, fill: document.getElementById('bar-hunger'), num: document.getElementById('val-hunger') },
    happy: { val: 90, fill: document.getElementById('bar-happy'), num: document.getElementById('val-happy') },
    energy: { val: 80, fill: document.getElementById('bar-energy'), num: document.getElementById('val-energy') },
    clean: { val: 88, fill: document.getElementById('bar-clean'), num: document.getElementById('val-clean') }
  };

  let activePreset = PRESETS[0];
  let activeMood = 'happy';
  let activeSpeciesFilter = 'cat';
  let isNight = false;
  const moodNames = {
    happy: 'Happy',
    petting: 'Purring',
    eating: 'Snack time',
    ball: 'Playful',
    clean: 'Fresh & clean',
    sleep: 'Napping'
  };

  const prefersReduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  const clampStat = n => Math.max(10, Math.min(100, n));

  function updateStatDisplay() {
    for (const key of Object.keys(statBars)) {
      const s = statBars[key];
      if (s.fill) s.fill.style.width = `${s.val}%`;
      if (s.num) s.num.textContent = `${s.val}`;
    }
    if (moodTagEl) {
      moodTagEl.textContent = moodNames[activeMood] || 'Happy';
    }
  }

  function renderMeadowScene() {
    if (!meadowBgSvg) return;
    const frag = document.createDocumentFragment();
    if (isNight) {
      frag.appendChild(svgEl('path', {
        d: 'M 172 24 C 154 24 146 40 153 54 C 160 66 176 66 184 56 C 172 60 162 52 162 40 C 162 32 166 26 172 24 Z',
        fill: '#FFE699'
      }));
      frag.appendChild(svgEl('path', {
        d: 'M 34 32 Q 34 37 39 37 Q 34 37 34 42 Q 34 37 29 37 Q 34 37 34 32 Z M 76 52 Q 76 56 80 56 Q 76 56 76 60 Q 76 56 72 56 Q 76 56 76 52 Z M 118 28 Q 118 33 123 33 Q 118 33 118 38 Q 118 33 113 33 Q 118 33 118 28 Z',
        fill: '#FFF8D6'
      }));
      frag.appendChild(svgEl('path', { d: 'M 0 144 Q 55 122 108 140 Q 158 156 200 134 L 200 300 L 0 300 Z', fill: '#24304E' }));
      frag.appendChild(svgEl('path', { d: 'M 0 146 L 200 146 L 200 151 L 0 151 Z M 0 158 L 200 158 L 200 163 L 0 163 Z', fill: '#3E4C6E' }));
      frag.appendChild(svgEl('path', { d: 'M 0 162 Q 68 148 132 164 Q 170 174 200 160 L 200 300 L 0 300 Z', fill: '#2F3E62' }));
      frag.appendChild(svgEl('path', { d: 'M 26 186 Q 100 176 174 186 Q 184 226 174 268 Q 100 278 26 268 Q 16 226 26 186 Z', fill: '#39486E' }));
    } else {
      frag.appendChild(svgEl('path', { d: 'M 140 44 A 26 26 0 1 0 192 44 A 26 26 0 1 0 140 44 Z', fill: 'rgba(255,230,153,0.45)' }));
      frag.appendChild(svgEl('path', { d: 'M 148 44 A 18 18 0 1 0 184 44 A 18 18 0 1 0 148 44 Z', fill: '#FFD166' }));
      frag.appendChild(svgEl('path', {
        d: 'M 20 58 A 10 9 0 0 1 36 50 A 13 11 0 0 1 60 52 A 9 8 0 0 1 70 64 L 20 64 Z M 102 78 A 8 7 0 0 1 116 72 A 10 9 0 0 1 134 74 A 8 7 0 0 1 142 84 L 102 84 Z',
        fill: '#FFFFFF',
        'fill-opacity': '0.9'
      }));
      frag.appendChild(svgEl('path', { d: 'M 0 144 Q 55 122 108 140 Q 158 156 200 134 L 200 300 L 0 300 Z', fill: '#BAE09B' }));
      frag.appendChild(svgEl('path', { d: 'M 0 146 L 200 146 L 200 151 L 0 151 Z M 0 158 L 200 158 L 200 163 L 0 163 Z', fill: '#DAB68C' }));
      frag.appendChild(svgEl('path', {
        d: 'M 10 138 Q 14 132 18 138 L 18 168 L 10 168 Z M 42 138 Q 46 132 50 138 L 50 168 L 42 168 Z M 74 138 Q 78 132 82 138 L 82 168 L 74 168 Z M 118 138 Q 122 132 126 138 L 126 168 L 118 168 Z M 150 138 Q 154 132 158 138 L 158 168 L 150 168 Z M 182 138 Q 186 132 190 138 L 190 168 L 182 168 Z',
        fill: '#E7C7A1'
      }));
      frag.appendChild(svgEl('path', { d: 'M 0 162 Q 68 148 132 164 Q 170 174 200 160 L 200 300 L 0 300 Z', fill: '#D2ECC0' }));
      frag.appendChild(svgEl('path', { d: 'M 26 186 Q 100 176 174 186 Q 184 226 174 268 Q 100 278 26 268 Q 16 226 26 186 Z', fill: '#F9E5C8' }));
    }
    meadowBgSvg.replaceChildren(frag);
  }

  let idleTimeline = null;
  function bindPetMotion() {
    if (idleTimeline) {
      idleTimeline.kill();
      idleTimeline = null;
    }
    if (prefersReduced || typeof window.gsap === 'undefined' || !stagePetEl) return;
    const g = window.gsap;
    const body = stagePetEl.querySelector('.mw-pet-body');
    const tail = stagePetEl.querySelector('.mw-pet-tail');
    const head = stagePetEl.querySelector('.mw-pet-head');
    const fx = stagePetEl.querySelector('.mw-fx');
    idleTimeline = g.timeline({ repeat: -1, yoyo: true });
    if (body) {
      g.set(body, { transformOrigin: '100px 156px' });
      idleTimeline.to(body, { scaleY: 1.04, duration: 1.25, ease: 'sine.inOut' }, 0);
    }
    if (head) {
      g.set(head, { transformOrigin: '100px 108px' });
      idleTimeline.to(head, { y: -1.8, rotation: 1.6, duration: 1.25, ease: 'sine.inOut' }, 0);
    }
    if (tail) {
      g.set(tail, { transformOrigin: '120px 144px' });
      idleTimeline.to(tail, { rotation: 8, duration: 0.9, ease: 'sine.inOut' }, 0);
    }
    if (fx) {
      g.fromTo(fx, { y: 4, opacity: 0.4 }, { y: -6, opacity: 1, duration: 0.9, repeat: -1, yoyo: true, ease: 'sine.inOut' });
    }
  }

  function renderPets() {
    if (stagePetEl) {
      populatePetSvg(stagePetEl, activePreset, activeMood);
    }
    if (roamerSvgEl) {
      populatePetSvg(roamerSvgEl, activePreset, 'neutral');
    }
    if (titleEl) {
      titleEl.textContent = `${activePreset.defaultName} · ${activePreset.name}`;
    }
    bindPetMotion();
  }

  function renderQuickChips() {
    if (!breedStrip) return;
    const ids = ['cat_tabby_grey', 'cat_tabby_ginger', 'cat_calico', 'dog_shiba', 'dog_corgi', 'dog_samoyed'];
    const frag = document.createDocumentFragment();
    ids.forEach(id => {
      const p = PRESETS.find(item => item.id === id);
      if (!p) return;
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `chip${p.id === activePreset.id ? ' is-active' : ''}`;
      btn.textContent = p.name;
      btn.addEventListener('click', () => {
        activePreset = p;
        renderPets();
        renderQuickChips();
        renderBreedGrid();
      });
      frag.appendChild(btn);
    });
    breedStrip.replaceChildren(frag);
  }

  function renderBreedGrid() {
    if (!catalogGrid) return;
    const list = PRESETS.filter(p => p.species === activeSpeciesFilter);
    const frag = document.createDocumentFragment();
    list.forEach(p => {
      const card = document.createElement('button');
      card.type = 'button';
      card.className = `breed-card${p.id === activePreset.id ? ' is-selected' : ''}`;
      card.setAttribute('aria-label', `Select ${p.name}, default name ${p.defaultName}`);

      const previewSvg = svgEl('svg', { viewBox: '0 0 200 200', 'aria-hidden': 'true' });
      populatePetSvg(previewSvg, p, 'neutral');

      const nameSpan = document.createElement('span');
      nameSpan.className = 'breed-card__name';
      nameSpan.textContent = p.name;

      const subSpan = document.createElement('span');
      subSpan.className = 'breed-card__sub';
      subSpan.textContent = `Default: ${p.defaultName}`;

      card.appendChild(previewSvg);
      card.appendChild(nameSpan);
      card.appendChild(subSpan);
      card.addEventListener('click', () => {
        activePreset = p;
        renderPets();
        renderQuickChips();
        renderBreedGrid();
      });
      frag.appendChild(card);
    });
    catalogGrid.replaceChildren(frag);
  }

  document.querySelectorAll('[data-pet-action]').forEach(btn => {
    btn.addEventListener('click', () => {
      const action = btn.getAttribute('data-pet-action');
      document.querySelectorAll('[data-pet-action]').forEach(el => el.setAttribute('aria-pressed', el === btn ? 'true' : 'false'));
      if (action === 'feed') {
        activeMood = 'eating';
        statBars.hunger.val = clampStat(statBars.hunger.val + 18);
      } else if (action === 'pet') {
        activeMood = 'petting';
        statBars.happy.val = clampStat(statBars.happy.val + 8);
      } else if (action === 'ball') {
        activeMood = 'ball';
        statBars.happy.val = clampStat(statBars.happy.val + 15);
        statBars.energy.val = clampStat(statBars.energy.val - 8);
        statBars.hunger.val = clampStat(statBars.hunger.val - 3);
      } else if (action === 'clean') {
        activeMood = 'clean';
        statBars.clean.val = clampStat(statBars.clean.val + 25);
      } else if (action === 'sleep') {
        activeMood = 'sleep';
        statBars.energy.val = clampStat(statBars.energy.val + 20);
      }
      updateStatDisplay();
      renderPets();
    });
  });

  if (stagePetEl) {
    stagePetEl.addEventListener('click', () => {
      activeMood = 'petting';
      statBars.happy.val = clampStat(statBars.happy.val + 5);
      updateStatDisplay();
      renderPets();
    });
  }

  if (skyBtn && phoneEl) {
    skyBtn.addEventListener('click', () => {
      isNight = !isNight;
      phoneEl.classList.toggle('is-night', isNight);
      skyBtn.textContent = isNight ? 'Night' : 'Day';
      skyBtn.setAttribute('aria-pressed', isNight ? 'true' : 'false');
      renderMeadowScene();
    });
  }

  if (tabCats && tabDogs) {
    const syncTabs = species => {
      activeSpeciesFilter = species;
      tabCats.classList.toggle('is-active', species === 'cat');
      tabDogs.classList.toggle('is-active', species === 'dog');
      tabCats.setAttribute('aria-selected', species === 'cat' ? 'true' : 'false');
      tabDogs.setAttribute('aria-selected', species === 'dog' ? 'true' : 'false');
      renderBreedGrid();
    };
    tabCats.addEventListener('click', () => syncTabs('cat'));
    tabDogs.addEventListener('click', () => syncTabs('dog'));
  }

  function initMotionAndScroll() {
    if (prefersReduced) return;
    const g = window.gsap;
    if (g && typeof window.ScrollTrigger !== 'undefined') {
      g.registerPlugin(window.ScrollTrigger);
    }
    if (typeof window.Lenis === 'function') {
      const lenis = new window.Lenis({ duration: 1.0, smoothWheel: true });
      if (typeof window.ScrollTrigger !== 'undefined') {
        lenis.on('scroll', window.ScrollTrigger.update);
      }
      if (g) {
        g.ticker.add(time => lenis.raf(time * 1000));
        g.ticker.lagSmoothing(0);
      } else {
        const raf = t => {
          lenis.raf(t);
          requestAnimationFrame(raf);
        };
        requestAnimationFrame(raf);
      }
      document.querySelectorAll('a[href^="#"]').forEach(link => {
        link.addEventListener('click', e => {
          const href = link.getAttribute('href');
          if (!href || href.length < 2) return;
          const target = document.getElementById(href.slice(1));
          if (!target) return;
          e.preventDefault();
          lenis.scrollTo(target, { offset: -72 });
        });
      });
    }

    if (g && roamerWrapEl) {
      const roamTl = g.timeline({ repeat: -1 });
      roamTl
        .set(roamerWrapEl, { scaleX: 1 })
        .to(roamerWrapEl, { x: 180, duration: 3.4, ease: 'sine.inOut' })
        .to(roamerWrapEl, { y: -8, duration: 0.25, yoyo: true, repeat: 1, ease: 'power1.out' })
        .set(roamerWrapEl, { scaleX: -1 })
        .to(roamerWrapEl, { x: 12, duration: 3.4, ease: 'sine.inOut' })
        .set(roamerWrapEl, { scaleX: 1 });
    }

    if (g && typeof window.ScrollTrigger !== 'undefined') {
      g.from('.setup-card', {
        y: 20,
        opacity: 0,
        duration: 0.55,
        stagger: 0.1,
        ease: 'power2.out',
        clearProps: 'transform,opacity',
        scrollTrigger: {
          trigger: '#setup-guide',
          start: 'top 80%',
          once: true
        }
      });
    }
  }

  renderMeadowScene();
  updateStatDisplay();
  renderPets();
  renderQuickChips();
  renderBreedGrid();
  initMotionAndScroll();
})();
